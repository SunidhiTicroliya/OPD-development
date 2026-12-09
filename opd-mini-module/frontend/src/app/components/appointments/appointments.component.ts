import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Appointment, Patient } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-appointments',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './appointments.component.html',
  styleUrl: './appointments.component.css',
})
export class AppointmentsComponent implements OnInit {
  private readonly api = inject(OpdApiService);
  private readonly route = inject(ActivatedRoute);

  patients: Patient[] = [];
  appointments: Appointment[] = [];
  viewMode: 'today' | 'all' = 'today';

  loading = false;
  submitting = false;
  formSubmitted = false;
  statusMessage = '';
  errorMessage = '';

  selectedPatientId: number | null = null;
  doctorName = '';
  appointmentTime = this.getDefaultDateTimeLocal();

  readonly suggestedDoctors = [
    'Dr. Meera Nair (General Medicine)',
    'Dr. Arjun Verma (Pediatrics)',
    'Dr. Priya Patel (ENT)',
    'Dr. Rohan Deshmukh (Orthopedics)',
  ];

  ngOnInit(): void {
    const patientIdParam = this.route.snapshot.queryParamMap.get('patientId');
    if (patientIdParam && !Number.isNaN(Number(patientIdParam))) {
      this.selectedPatientId = Number(patientIdParam);
    }

    this.loadPatients();
    this.loadAppointments();
  }

  loadPatients(): void {
    this.api.listPatients().subscribe({
      next: (data) => {
        this.patients = data;
      },
      error: () => {
        this.errorMessage = 'Unable to load patients list for booking.';
      },
    });
  }

  loadAppointments(): void {
    this.loading = true;
    this.errorMessage = '';
    const request$ =
      this.viewMode === 'today'
        ? this.api.getTodayAppointments()
        : this.api.getAllAppointments();

    request$.subscribe({
      next: (data) => {
        this.appointments = data;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.error?.message || 'Unable to load appointments.';
      },
    });
  }

  switchView(mode: 'today' | 'all'): void {
    if (this.viewMode === mode) {
      return;
    }
    this.viewMode = mode;
    this.loadAppointments();
  }

  onBookSubmit(form: NgForm): void {
    this.formSubmitted = true;
    this.statusMessage = '';
    this.errorMessage = '';

    if (form.invalid || !this.selectedPatientId) {
      return;
    }

    this.submitting = true;
    this.api
      .bookAppointment({
        patientId: Number(this.selectedPatientId),
        doctorName: this.doctorName.trim(),
        appointmentTime: this.appointmentTime,
      })
      .subscribe({
        next: (booked) => {
          this.submitting = false;
          this.formSubmitted = false;
          this.statusMessage = `Appointment #${booked.id} booked for ${booked.patientName} with ${booked.doctorName}.`;
          this.doctorName = '';
          this.appointmentTime = this.getDefaultDateTimeLocal();
          this.loadAppointments();
        },
        error: (err) => {
          this.submitting = false;
          this.errorMessage = err?.error?.message || 'Failed to book appointment.';
        },
      });
  }

  private getDefaultDateTimeLocal(): string {
    const now = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`;
  }
}
