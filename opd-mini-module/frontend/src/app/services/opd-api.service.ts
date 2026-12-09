import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Appointment,
  AppointmentRequest,
  AppointmentStatus,
  Consultation,
  ConsultationRequest,
  Patient,
  PatientRequest,
} from '../models/opd.models';

@Injectable({
  providedIn: 'root',
})
export class OpdApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  // --- Patient Registration ---
  listPatients(search?: string): Observable<Patient[]> {
    let params = new HttpParams();
    if (search && search.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, { params });
  }

  createPatient(payload: PatientRequest): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, payload);
  }

  // --- Appointment Booking ---
  bookAppointment(payload: AppointmentRequest): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments`, payload);
  }

  getTodayAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments/today`);
  }

  getAllAppointments(status?: AppointmentStatus): Observable<Appointment[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`, { params });
  }

  getAppointment(id: number): Observable<Appointment> {
    return this.http.get<Appointment>(`${this.baseUrl}/appointments/${id}`);
  }

  // --- Consultation Summary ---
  completeConsultation(payload: ConsultationRequest): Observable<Consultation> {
    return this.http.post<Consultation>(`${this.baseUrl}/consultations`, payload);
  }

  getCompletedConsultationsForPatient(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${this.baseUrl}/consultations/patient/${patientId}`);
  }

  getConsultationByAppointment(appointmentId: number): Observable<Consultation> {
    return this.http.get<Consultation>(`${this.baseUrl}/consultations/appointment/${appointmentId}`);
  }
}
