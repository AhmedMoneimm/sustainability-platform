import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { DashboardOverviewComponent } from './components/dashboard/dashboard.component';
import { AssetMapComponent } from './components/asset-map/asset-map.component';
import { AlertTimelineComponent } from './components/alert-timeline/alert-timeline.component';
import { NavbarComponent } from './components/navbar/navbar.component';
import { HomeComponent } from './components/home/home.component';
import { AssetsPageComponent } from './components/assets-page/assets-page.component';
import { TelemetryPageComponent } from './components/telemetry-page/telemetry-page.component';
import { AlertsPageComponent } from './components/alerts-page/alerts-page.component';
import { ReportsComponent } from './components/reports/reports.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { OAuth2RedirectComponent } from './components/oauth2-redirect/oauth2-redirect.component';
import { AssetModalComponent } from './components/asset-modal/asset-modal.component';
import { AssetDetailsComponent } from './components/asset-details/asset-details.component';
import { SettingsPageComponent } from './components/settings-page/settings-page.component';
import { AuthInterceptor } from './interceptors/auth.interceptor';

@NgModule({
  declarations: [
    AppComponent,
    DashboardOverviewComponent,
    AssetMapComponent,
    AlertTimelineComponent,
    NavbarComponent,
    HomeComponent,
    AssetsPageComponent,
    AssetDetailsComponent,
    TelemetryPageComponent,
    AlertsPageComponent,
    ReportsComponent,
    SettingsPageComponent,
    LoginComponent,
    RegisterComponent,
    OAuth2RedirectComponent,
    AssetModalComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
