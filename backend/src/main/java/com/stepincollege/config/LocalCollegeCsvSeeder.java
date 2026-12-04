package com.stepincollege.config;

import com.stepincollege.college.College;
import com.stepincollege.college.CollegeRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

@Configuration @Profile("local")
public class LocalCollegeCsvSeeder {
    @Bean ApplicationRunner seedUserCollegeList(CollegeRepository colleges) {
        return args -> {
            ClassPathResource resource = new ClassPathResource("data/all-institutions.csv");
            if (!resource.exists()) return;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String headerLine = reader.readLine(); if (headerLine == null) return;
                List<String> header = parse(headerLine); Map<String,Integer> index = new HashMap<>();
                for (int i=0;i<header.size();i++) index.put(header.get(i).replace("\uFEFF", "").trim(), i);
                String line;
                while ((line=reader.readLine()) != null) {
                    List<String> cells=parse(line); String name=value(cells,index,"College"); if(name.isBlank()) continue;
                    String slug=slug(name); if(colleges.findBySlug(slug).isPresent()) continue;
                    String place=value(cells,index,"Place (Area)");
                    College c=new College(); c.setName(name); c.setSlug(slug); c.setInstitutionType(value(cells,index,"Type"));
                    c.setCollegeCategory(value(cells,index,"Category")); c.setOwnership(value(cells,index,"Type"));
                    String state=value(cells,index,"State"); if(state.isBlank()) state="Rajasthan";
                    String city=value(cells,index,"City"); if(city.isBlank()) city=state.equals("Rajasthan")?(place.toLowerCase(Locale.ROOT).contains("jobner")?"Jobner":"Jaipur"):place.split("[,(]")[0].trim();
                    c.setCity(city); c.setDistrict(state.equals("Rajasthan")&&city.equalsIgnoreCase("Jaipur")?"Jaipur":null); c.setState(state);
                    c.setPlaceArea(place); c.setRankNote(value(cells,index,"Rank")); c.setEntranceExam(value(cells,index,"Entrance Exam"));
                    c.setMainCourses(value(cells,index,"Main Courses")); c.setDataNote(value(cells,index,"Data Note"));
                    c.setVerificationStatus("UNVERIFIED"); c.setAdmissionStatus("UNKNOWN");
                    if(name.startsWith("Malaviya National Institute of Technology")) {
                        c.setCampusImageUrl("/campuses/malaviya-national-institute-of-technology-mnit.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:Administrative_Building,_MNIT_Jaipur.jpg");
                    } else if(name.equals("Manipal University Jaipur")) {
                        c.setCampusImageUrl("/campuses/manipal-university-jaipur.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:Manipal_University_Jaipur.jpg");
                    } else if(name.equals("University of Rajasthan")) {
                        c.setCampusImageUrl("/campuses/university-of-rajasthan.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:Rajasthan_University_Gate.JPG");
                    } else if(name.equals("National Institute of Agricultural Marketing (NIAM)")) {
                        c.setCampusImageUrl("/campuses/national-institute-of-agricultural-marketing-niam.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:NIAM_Administrative_Building,_Jaipur.jpg");
                    } else if(name.equals("Indian Institute of Science (IISc)")) {
                        c.setCampusImageUrl("https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/IISc_Admin_Building.jpg/960px-IISc_Admin_Building.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:IISc_Admin_Building.jpg");
                    } else if(name.equals("IIT Bombay")) {
                        c.setCampusImageUrl("https://upload.wikimedia.org/wikipedia/commons/thumb/2/2e/IITBMainBuildingCROP.jpg/960px-IITBMainBuildingCROP.jpg");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:IITBMainBuildingCROP.jpg");
                    } else if(name.equals("IIT Kharagpur")) {
                        c.setCampusImageUrl("https://upload.wikimedia.org/wikipedia/commons/thumb/6/6e/Main_Building_-_Indian_Institute_of_Technology_-_Kharagpur_-_West_Midnapore_2013-01-26_3687.JPG/960px-Main_Building_-_Indian_Institute_of_Technology_-_Kharagpur_-_West_Midnapore_2013-01-26_3687.JPG");
                        c.setImageSourceUrl("https://commons.wikimedia.org/wiki/File:Main_Building_-_Indian_Institute_of_Technology_-_Kharagpur_-_West_Midnapore_2013-01-26_3687.JPG");
                    }
                    String suppliedImage=value(cells,index,"Campus Image URL");
                    if(!suppliedImage.isBlank()) {
                        c.setCampusImageUrl(suppliedImage);
                        c.setImageSourceUrl(value(cells,index,"Image Source URL"));
                    }
                    colleges.save(c);
                }
            }
        };
    }
    private static String value(List<String> cells, Map<String,Integer> index, String key){Integer i=index.get(key);return i==null||i>=cells.size()?"":cells.get(i).trim();}
    private static String slug(String value){String s=Normalizer.normalize(value,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");return s.length()>270?s.substring(0,270):s;}
    private static List<String> parse(String line){List<String> values=new ArrayList<>();StringBuilder cell=new StringBuilder();boolean quoted=false;for(int i=0;i<line.length();i++){char ch=line.charAt(i);if(ch=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){cell.append('"');i++;}else quoted=!quoted;}else if(ch==','&&!quoted){values.add(cell.toString());cell.setLength(0);}else cell.append(ch);}values.add(cell.toString());return values;}
}


