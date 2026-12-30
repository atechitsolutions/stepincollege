import React, {useEffect, useRef} from 'react';
import AdmissionPartnersPage, {initAdmissionPartnersPage} from './AdmissionPartnersPage.js';
import PartnerLoginPage, {initPartnerLoginPage} from './PartnerLoginPage.js';
import AdmissionPartnerDashboardPage, {initAdmissionPartnerDashboardPage} from './AdmissionPartnerDashboardPage.js';
import AdmissionPartnerAdminPage, {initAdmissionPartnerAdminPage} from './AdmissionPartnerAdminPage.js';

function StaticFeaturePage({render, init}) {
  const root=useRef(null);
  useEffect(()=>{ if(!root.current)return; root.current.innerHTML=render(); init(); return()=>{root.current.innerHTML='';}; },[render,init]);
  return <div ref={root}/>;
}
export const AdmissionPartnersRoute=()=> <StaticFeaturePage render={AdmissionPartnersPage} init={initAdmissionPartnersPage}/>;
export const PartnerLoginRoute=()=> <StaticFeaturePage render={PartnerLoginPage} init={initPartnerLoginPage}/>;
export const PartnerDashboardRoute=()=> <StaticFeaturePage render={AdmissionPartnerDashboardPage} init={initAdmissionPartnerDashboardPage}/>;
export const PartnerAdminRoute=()=> <StaticFeaturePage render={AdmissionPartnerAdminPage} init={initAdmissionPartnerAdminPage}/>;
