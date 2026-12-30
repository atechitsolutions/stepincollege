import React, {useEffect, useRef} from 'react';
import AdmissionPartnersPage, {initAdmissionPartnersPage} from './AdmissionPartnersPage.js';
import PartnerLoginPage, {initPartnerLoginPage} from './PartnerLoginPage.js';
import AdmissionPartnerDashboardPage, {initAdmissionPartnerDashboardPage} from './AdmissionPartnerDashboardPage.js';
import AdmissionPartnerAdminPage, {initAdmissionPartnerAdminPage} from './AdmissionPartnerAdminPage.js';

function StaticFeaturePage({render, init}) {
  const root=useRef(null);
  useEffect(()=>{ if(root.current && root.current.dataset.featureInitialized!=='true') { root.current.dataset.featureInitialized='true'; init(); } },[init]);
  return <div ref={root} dangerouslySetInnerHTML={{__html:render()}}/>;
}
export const AdmissionPartnersRoute=()=> <StaticFeaturePage render={AdmissionPartnersPage} init={initAdmissionPartnersPage}/>;
export const PartnerLoginRoute=()=> <StaticFeaturePage render={PartnerLoginPage} init={initPartnerLoginPage}/>;
export const PartnerDashboardRoute=()=> <StaticFeaturePage render={AdmissionPartnerDashboardPage} init={initAdmissionPartnerDashboardPage}/>;
export const PartnerAdminRoute=()=> <StaticFeaturePage render={AdmissionPartnerAdminPage} init={initAdmissionPartnerAdminPage}/>;

export function RouteRoot({home}) {
  const route=window.location.pathname;
  if(route==='/admission-partners') return <AdmissionPartnersRoute/>;
  if(route==='/partner-login') return <PartnerLoginRoute/>;
  if(route==='/partner-dashboard') return <PartnerDashboardRoute/>;
  if(route==='/admin/admission-partners') return <PartnerAdminRoute/>;
  return home;
}
