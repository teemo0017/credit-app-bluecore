import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { BackendError } from '../../core/models/api-response.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
})
export class RegisterComponent {
  private readonly fb   = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly loading      = signal(false);
  readonly errorMessage = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    nombre:         ['', [Validators.required, Validators.minLength(3)]],
    usuario:        ['', [Validators.required, Validators.minLength(3)]],
    correo:         ['', [Validators.required, Validators.email]],
    contrasena:     ['', [Validators.required, Validators.minLength(8)]],
    edad:           [null as unknown as number, [Validators.required, Validators.min(18), Validators.max(100)]],
    sexo:           ['', Validators.required],
    identificacion: ['', [Validators.required, Validators.minLength(5)]],
    telefono:       ['', [Validators.required, Validators.minLength(8)]],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);

    const raw = this.form.getRawValue();

    this.auth.registro({ ...raw, edad: Number(raw.edad) }).subscribe({
      next: () => this.router.navigate(['/mis-solicitudes']),
      error: (err: BackendError) => {
        this.errorMessage.set(err.message);
        this.loading.set(false);
      },
    });
  }
}
