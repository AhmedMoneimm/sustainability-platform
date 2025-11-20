import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { TelemetryPoint } from '../../models/telemetry.model';

@Component({
  selector: 'app-telemetry-page',
  templateUrl: './telemetry-page.component.html',
  styleUrls: ['./telemetry-page.component.scss']
})
export class TelemetryPageComponent implements OnInit {
  telemetry: TelemetryPoint[] = [];
  loading = true;
  showAddModal = false;
  assets: any[] = [];
  selectedAssetId: number = 0;
  energyUsage: number = 0;
  carbonIntensity: number = 0;

  constructor(private dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.loadTelemetry();
    this.loadAssets();
  }

  loadTelemetry(): void {
    this.loading = true;
    this.dashboardService.getTelemetry().subscribe({
      next: (data) => {
        this.telemetry = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading telemetry:', err);
        this.loading = false;
      }
    });
  }

  loadAssets(): void {
    this.dashboardService.getAssets().subscribe({
      next: (data) => {
        this.assets = data;
      },
      error: (err) => {
        console.error('Error loading assets:', err);
      }
    });
  }

  openAddModal(): void {
    this.showAddModal = true;
  }

  closeAddModal(): void {
    this.showAddModal = false;
  }

  createTelemetry(data: any): void {
    this.dashboardService.createTelemetry(data).subscribe({
      next: (created) => {
        this.telemetry.unshift(created);
        this.closeAddModal();
      },
      error: (err) => {
        console.error('Error creating telemetry:', err);
        alert('Failed to create telemetry record');
      }
    });
  }

  deleteTelemetry(id: number): void {
    if (confirm('Are you sure you want to delete this telemetry record?')) {
      this.dashboardService.deleteTelemetry(id).subscribe({
        next: () => {
          this.telemetry = this.telemetry.filter(t => t.id !== id);
        },
        error: (err) => {
          console.error('Error deleting telemetry:', err);
          alert('Failed to delete telemetry record');
        }
      });
    }
  }

  getAvgEnergy(): number {
    if (this.telemetry.length === 0) return 0;
    return this.telemetry.reduce((sum, t) => sum + t.energyUsage, 0) / this.telemetry.length;
  }

  getAvgCarbon(): number {
    if (this.telemetry.length === 0) return 0;
    return this.telemetry.reduce((sum, t) => sum + t.carbonIntensity, 0) / this.telemetry.length;
  }
}

