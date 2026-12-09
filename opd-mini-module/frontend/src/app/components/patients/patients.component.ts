import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Patient, PatientRequest } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-patients',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './patients.component.html',
  styleUrl: './patients.component.css',
})
export class PatientsComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  patients: Patient[] = [];
  searchQuery = '';
  loading = false;
  submitting = false;
  formSubmitted = false;

  statusMessage = '';
  errorMessage = '';

  newPatient: PatientRequest = {
    name: '',
    gender: 'Male',
    age: 25,
    phone: '',
  };

  ngOnInit(): void {
    this.loadPatients();
  }

  loadPatients(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.listPatients(this.searchQuery).subscribe({
      next: (data) => {
        this.patients = data;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.error?.message || 'Unable to load patients. Make sure the backend server is running.';
      },
    });
  }

  onSearchSubmit(): void {
    this.loadPatients();
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.loadPatients();
  }

  onRegisterSubmit(form: NgForm): void {
    this.formSubmitted = true;
    this.statusMessage = '';
    this.errorMessage = '';

    if (form.invalid) {
      return;
    }

    this.submitting = true;
    this.api.createPatient({
      name: this.newPatient.name.trim(),
      gender: this.newPatient.gender,
      age: Number(this.newPatient.age),
      phone: this.newPatient.phone.trim(),
    }).subscribe({
      next: (created) => {
        this.submitting = false;
        this.formSubmitted = false;
        this.statusMessage = `Patient "${created.name}" registered (ID #${created.id}).`;
        form.resetForm({
          name: '',
          gender: 'Male',
          age: 25,
          phone: '',
        });
        this.searchQuery = '';
        this.loadPatients();
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to register patient.';
      },
    });
  }
}
