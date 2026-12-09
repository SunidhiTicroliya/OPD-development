import { Routes } from '@angular/router';
import { PatientsComponent } from './components/patients/patients.component';
import { AppointmentsComponent } from './components/appointments/appointments.component';
import { ConsultationComponent } from './components/consultation/consultation.component';

export const routes: Routes = [
  { path: '', redirectTo: 'patients', pathMatch: 'full' },
  { path: 'patients', component: PatientsComponent, title: 'Patients — OPD Mini-Module' },
  { path: 'appointments', component: AppointmentsComponent, title: 'Appointments — OPD Mini-Module' },
  { path: 'consultation', component: ConsultationComponent, title: 'Consultation — OPD Mini-Module' },
  { path: '**', redirectTo: 'patients' },
];
