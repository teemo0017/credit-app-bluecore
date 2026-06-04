import { Routes } from '@angular/router';
import { adminGuard }   from './core/guards/admin.guard';
import { usuarioGuard } from './core/guards/usuario.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.component').then(m => m.LoginComponent),
  },
  {
    path: 'registro',
    loadComponent: () =>
      import('./features/register/register.component').then(m => m.RegisterComponent),
  },
  {
    path: 'solicitudes',
    canActivate: [adminGuard],
    loadComponent: () =>
      import('./features/credit-list/credit-list.component').then(m => m.CreditListComponent),
  },
  {
    path: 'mis-solicitudes',
    canActivate: [usuarioGuard],
    loadComponent: () =>
      import('./features/credit-list/credit-list.component').then(m => m.CreditListComponent),
  },
  {
    path: 'mis-solicitudes/nueva',
    canActivate: [usuarioGuard],
    loadComponent: () =>
      import('./features/credit-form/credit-form.component').then(m => m.CreditFormComponent),
  },
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: '**', redirectTo: 'login' },
];
