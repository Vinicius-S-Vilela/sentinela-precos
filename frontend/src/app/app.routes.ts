import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { LoginComponent } from './pages/login/login.component';
import { authGuard } from './pages/dashboard/guards/auth-guard';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    // { path: 'register', component: RegisterComponent }, // Fazer depois
    
    // ROTA PROTEGIDA PELO GUARD
    { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] }
];