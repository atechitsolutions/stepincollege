export const brandingServices = [
  {
    id: 'online',
    icon: 'globe',
    eyebrow: 'DIGITAL REACH',
    title: 'Online Branding',
    description: 'Meet students where they research, compare, and make their next move.',
    features: [
      'Featured College Listing',
      'Homepage Banner Promotion',
      'Admission Lead Generation',
      'Social Media Marketing',
      'Email Campaigns',
      'WhatsApp Outreach',
      'Webinar Promotions',
    ],
    action: 'Start Online Campaign',
    campaign: 'Online Branding',
  },
  {
    id: 'offline',
    icon: 'building',
    eyebrow: 'IN-PERSON CONNECTIONS',
    title: 'Offline Branding',
    description: 'Build trust in local communities through face-to-face student outreach.',
    features: [
      'School Outreach Programs',
      'Education Fairs',
      'Career Seminars',
      'College Roadshows',
      'Local City Campaigns',
      'Flyer Distribution',
      'Admission Awareness Drives',
    ],
    action: 'Start Offline Campaign',
    campaign: 'Offline Branding',
  },
];

export const pricingPlans = [
  {
    id: 'starter',
    name: 'Starter',
    description: 'A focused first step to get discovered.',
    monthlyPrice: 9999,
    annualPrice: 119988,
    features: ['Featured Listing', 'Basic Analytics', '30 Leads/month'],
    action: 'Choose Starter',
    campaign: 'Online Branding',
  },
  {
    id: 'growth',
    name: 'Growth',
    description: 'More reach and momentum for your next intake.',
    monthlyPrice: 24999,
    annualPrice: 299988,
    features: ['Homepage Promotion', 'Lead Generation', 'Social Campaign', 'Event Promotion'],
    action: 'Choose Growth',
    campaign: 'Full Branding Package',
    featured: true,
  },
  {
    id: 'enterprise',
    name: 'Enterprise',
    description: 'A tailored plan for ambitious, multi-location teams.',
    monthlyPrice: null,
    annualPrice: null,
    features: ['Dedicated Manager', 'School Outreach', 'Multi-City Campaigns', 'Custom Advertising'],
    action: 'Talk to our team',
    campaign: 'Full Branding Package',
  },
];

export const brandingMetrics = [
  { value: 10000, suffix: '+', label: 'Students Reached' },
  { value: 500, suffix: '+', label: 'Institution Partners' },
  { value: 50000, suffix: '+', label: 'Leads Generated' },
  { value: 95, suffix: '%', label: 'Satisfaction' },
];

export const brandingCaseStudy = {
  institution: 'ABC University',
  result: 'Admission inquiries increased by 220%',
  campaign: 'Digital + Educational Fair',
  duration: '3 Months',
  note: 'Illustrative example for campaign planning.',
};
