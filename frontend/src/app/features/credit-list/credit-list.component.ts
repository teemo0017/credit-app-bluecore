import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { CreditService } from '../../core/services/credit.service';
import { AuthService } from '../../core/services/auth.service';
import { SolicitudCredito, EstadoCredito, CambiarEstadoRequest } from '../../core/models/credit.model';
import { BackendError } from '../../core/models/api-response.model';

@Component({
  selector: 'app-credit-list',
  standalone: true,
  imports: [FormsModule, RouterLink, CurrencyPipe, DatePipe],
  templateUrl: './credit-list.component.html',
})
export class CreditListComponent implements OnInit {
  private readonly creditService = inject(CreditService);
  readonly auth                  = inject(AuthService);
  private readonly router        = inject(Router);

  readonly solicitudes   = signal<SolicitudCredito[]>([]);
  readonly loading       = signal(false);
  readonly errorMessage  = signal<string | null>(null);
  readonly estadoFiltro  = signal<EstadoCredito | ''>('');

  readonly estados: EstadoCredito[] = ['PENDIENTE', 'APROBADO', 'RECHAZADO'];

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    const obs = this.auth.isAdmin()
      ? this.creditService.list(this.estadoFiltro())
      : this.creditService.misSolicitudes();

    obs.subscribe({
      next: data => {
        this.solicitudes.set(data);
        this.loading.set(false);
      },
      error: (err: BackendError) => {
        this.errorMessage.set(err.message);
        this.loading.set(false);
      },
    });
  }

  onFiltroChange(value: string): void {
    this.estadoFiltro.set(value as EstadoCredito | '');
    this.cargar();
  }

  decidir(solicitud: SolicitudCredito, estado: Exclude<EstadoCredito, 'PENDIENTE'>): void {
    const verbo = estado === 'APROBADO' ? 'aprobar' : 'rechazar';
    const comentario = window.prompt(`Comentario para ${verbo} la solicitud #${solicitud.id}:`, '') ?? '';

    if (!comentario.trim()) return;

    const request: CambiarEstadoRequest = { estado, comentario };

    this.creditService.cambiarEstado(solicitud.id, request).subscribe({
      next: () => this.cargar(),
      error: (err: BackendError) => this.errorMessage.set(err.message),
    });
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
