import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Appointment, Consultation, Patient } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-consultation',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './consultation.component.html',
  styleUrl: './consultation.component.css',
})
export class ConsultationComponent implements OnInit {
  private readonly api = inject(OpdApiService);
  private readonly route = inject(ActivatedRoute);

  scheduledAppointments: Appointment[] = [];
  patients: Patient[] = [];
  completedConsultations: Consultation[] = [];

  selectedAppointmentId: number | null = null;
  selectedAppointment: Appointment | null = null;
  existingConsultation: Consultation | null = null;

  selectedPatientId: number | null = null;

  bloodPressure = '';
  temperature = '';
  notes = '';

  loadingHistory = false;
  submitting = false;
  formSubmitted = false;
  statusMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    const apptParam = this.route.snapshot.queryParamMap.get('appointmentId');
    const patientParam = this.route.snapshot.queryParamMap.get('patientId');

    if (patientParam && !Number.isNaN(Number(patientParam))) {
      this.selectedPatientId = Number(patientParam);
      this.loadPatientConsultations(this.selectedPatientId);
    }

    if (apptParam && !Number.isNaN(Number(apptParam))) {
      this.selectedAppointmentId = Number(apptParam);
      this.loadAppointmentDetails(this.selectedAppointmentId);
    }

    this.loadScheduledAppointments();
    this.loadPatients();
  }

  loadScheduledAppointments(): void {
    this.api.getAllAppointments('SCHEDULED').subscribe({
      next: (data) => {
        this.scheduledAppointments = data;
      },
      error: () => {
        this.errorMessage = 'Unable to load pending appointments.';
      },
    });
  }

  loadPatients(): void {
    this.api.listPatients().subscribe({
      next: (data) => {
        this.patients = data;
        if (!this.selectedPatientId && data.length > 0) {
          this.selectedPatientId = data[0].id;
          this.loadPatientConsultations(this.selectedPatientId);
        }
      },
    });
  }

  onAppointmentChange(appointmentId: number | null): void {
    this.selectedAppointmentId = appointmentId;
    this.existingConsultation = null;
    this.selectedAppointment = null;
    this.statusMessage = '';
    this.errorMessage = '';

    if (appointmentId) {
      this.loadAppointmentDetails(appointmentId);
    }
  }

  private loadAppointmentDetails(appointmentId: number): void {
    this.api.getAppointment(appointmentId).subscribe({
      next: (appt) => {
        this.selectedAppointment = appt;
        this.selectedPatientId = appt.patientId;
        this.loadPatientConsultations(appt.patientId);

        if (appt.status === 'COMPLETED') {
          this.api.getConsultationByAppointment(appointmentId).subscribe({
            next: (consult) => {
              this.existingConsultation = consult;
            },
          });
        } else {
          this.existingConsultation = null;
        }
      },
      error: () => {
        this.errorMessage = 'Selected appointment could not be loaded.';
      },
    });
  }

  onPatientFilterChange(patientId: number | null): void {
    this.selectedPatientId = patientId;
    if (patientId) {
      this.loadPatientConsultations(patientId);
    } else {
      this.completedConsultations = [];
    }
  }

  loadPatientConsultations(patientId: number): void {
    this.loadingHistory = true;
    this.api.getCompletedConsultationsForPatient(patientId).subscribe({
      next: (data) => {
        this.completedConsultations = data;
        this.loadingHistory = false;
      },
      error: () => {
        this.completedConsultations = [];
        this.loadingHistory = false;
      },
    });
  }

  onCompleteSubmit(form: NgForm): void {
    this.formSubmitted = true;
    this.statusMessage = '';
    this.errorMessage = '';

    if (form.invalid || !this.selectedAppointmentId) {
      return;
    }

    this.submitting = true;
    this.api
      .completeConsultation({
        appointmentId: Number(this.selectedAppointmentId),
        bloodPressure: this.bloodPressure.trim(),
        temperature: this.temperature.trim(),
        notes: this.notes.trim(),
      })
      .subscribe({
        next: (saved) => {
          this.submitting = false;
          this.formSubmitted = false;
          this.statusMessage = `Consultation completed for ${saved.patientName} (Appointment #${saved.appointmentId}).`;

          this.bloodPressure = '';
          this.temperature = '';
          this.notes = '';
          this.selectedPatientId = saved.patientId;
          this.selectedAppointmentId = null;
          this.selectedAppointment = null;
          this.existingConsultation = null;
          form.resetForm();

          this.loadScheduledAppointments();
          this.loadPatientConsultations(saved.patientId);
        },
        error: (err) => {
          this.submitting = false;
          this.errorMessage = err?.error?.message || 'Failed to save consultation summary.';
        },
      });
  }
}
