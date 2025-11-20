import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { AlertItem } from '../../models/alert.model';

@Component({
  selector: 'app-alerts-page',
  templateUrl: './alerts-page.component.html',
  styleUrls: ['./alerts-page.component.scss']
})
export class AlertsPageComponent implements OnInit {
  alerts: AlertItem[] = [];
  loading = true;

  constructor(private dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.loadAlerts();
  }

  loadAlerts(): void {
    this.loading = true;
    this.dashboardService.getAlerts().subscribe({
      next: (data) => {
        this.alerts = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading alerts:', err);
        this.loading = false;
      }
    });
  }

  getSeverityClass(severity: string): string {
    return severity.toLowerCase();
  }

  resolveAlert(id: number): void {
    if (confirm('Are you sure you want to resolve this alert?')) {
      this.dashboardService.resolveAlert(id).subscribe({
        next: () => {
          this.alerts = this.alerts.filter(a => a.id !== id);
        },
        error: (err) => {
          console.error('Error resolving alert:', err);
          alert('Failed to resolve alert');
        }
      });
    }
  }

  deleteAlert(id: number): void {
    if (confirm('Are you sure you want to permanently delete this alert?')) {
      this.dashboardService.deleteAlert(id).subscribe({
        next: () => {
          this.alerts = this.alerts.filter(a => a.id !== id);
        },
        error: (err) => {
          console.error('Error deleting alert:', err);
          alert('Failed to delete alert');
        }
      });
    }
  }
}
