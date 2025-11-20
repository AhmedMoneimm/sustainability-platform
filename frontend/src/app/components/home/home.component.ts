import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { DashboardService } from '../../services/dashboard.service';
import { AuthService } from '../../services/auth.service';
import { DashboardSummary } from '../../models/dashboard-summary.model';
import { Asset } from '../../models/asset.model';
import { TelemetryPoint } from '../../models/telemetry.model';
import { AlertItem } from '../../models/alert.model';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {
  summary?: DashboardSummary;
  assets: Asset[] = [];
  telemetry: TelemetryPoint[] = [];
  alerts: AlertItem[] = [];
  loading = true;
  isAuthenticated = false;

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.isAuthenticated = this.authService.isAuthenticated();

    if (this.isAuthenticated) {
      this.loadDashboardData();
    } else {
      this.loading = false;
    }
  }

  loadDashboardData(): void {
    forkJoin({
      summary: this.dashboardService.getSummary(),
      assets: this.dashboardService.getAssets(),
      telemetry: this.dashboardService.getTelemetry(),
      alerts: this.dashboardService.getAlerts()
    }).subscribe({
      next: ({ summary, assets, telemetry, alerts }) => {
        this.summary = summary;
        this.assets = assets;
        this.telemetry = telemetry;
        this.alerts = alerts;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading dashboard:', err);
        this.loading = false;
      }
    });
  }
}
