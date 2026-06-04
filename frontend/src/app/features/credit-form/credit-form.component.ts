import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { CreditService } from '../../core/services/credit.service';
import { BackendError } from '../../core/models/api-response.model';

@Component({
  selector: 'app-credit-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './credit-form.component.html',
})
export class CreditFormComponent {
  private readonly fb            = inject(FormBuilder);
  private readonly creditService = inject(CreditService);
  private readonly router        = inject(Router);

  readonly loading      = signal(false);
  readonly errorMessage = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    monto:         [1000,  [Validators.required, Validators.min(500), Validators.max(50000)]],
    plazoMeses:    [12,    [Validators.required, Validators.min(6),   Validators.max(60)]],
    ingresoMensual:[0,     [Validators.required, Validators.min(1)]],
    proposito:     ['',    [Validators.required, Validators.minLength(5)]],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);

    this.creditService.create(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/mis-solicitudes']),
      error: (err: BackendError) => {
        this.errorMessage.set(err.message);
        this.loading.set(false);
      },
    });
  }
}
