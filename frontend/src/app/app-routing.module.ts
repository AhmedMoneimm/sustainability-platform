import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { AssetsPageComponent } from './components/assets-page/assets-page.component';
import { AssetDetailsComponent } from './components/asset-details/asset-details.component';
import { TelemetryPageComponent } from './components/telemetry-page/telemetry-page.component';
import { AlertsPageComponent } from './components/alerts-page/alerts-page.component';
import { ReportsComponent } from './components/reports/reports.component';
import { SettingsPageComponent } from './components/settings-page/settings-page.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { OAuth2RedirectComponent } from './components/oauth2-redirect/oauth2-redirect.component';
import { AuthGuard } from './guards/auth.guard';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'oauth2/redirect', component: OAuth2RedirectComponent },
  { path: 'assets', component: AssetsPageComponent, canActivate: [AuthGuard] },
  { path: 'assets/:id', component: AssetDetailsComponent, canActivate: [AuthGuard] },
  { path: 'telemetry', component: TelemetryPageComponent, canActivate: [AuthGuard] },
  { path: 'alerts', component: AlertsPageComponent, canActivate: [AuthGuard] },
  { path: 'reports', component: ReportsComponent, canActivate: [AuthGuard] },
  { path: 'settings', component: SettingsPageComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
