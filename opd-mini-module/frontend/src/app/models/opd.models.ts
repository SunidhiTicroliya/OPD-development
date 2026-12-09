export interface Patient {
  id: number;
  name: string;
  gender: 'Male' | 'Female' | 'Other';
  age: number;
  phone: string;
  createdAt: string;
}

export interface PatientRequest {
  name: string;
  gender: 'Male' | 'Female' | 'Other';
  age: number;
  phone: string;
}

export type AppointmentStatus = 'SCHEDULED' | 'COMPLETED';

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  patientGender: string;
  patientAge: number;
  patientPhone: string;
  doctorName: string;
  appointmentTime: string;
  status: AppointmentStatus;
}

export interface AppointmentRequest {
  patientId: number;
  doctorName: string;
  appointmentTime: string;
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  doctorName: string;
  appointmentTime: string;
  bloodPressure: string;
  temperature: string;
  notes: string;
  completedAt: string;
  appointmentStatus: AppointmentStatus;
}

export interface ConsultationRequest {
  appointmentId: number;
  bloodPressure: string;
  temperature: string;
  notes: string;
}
