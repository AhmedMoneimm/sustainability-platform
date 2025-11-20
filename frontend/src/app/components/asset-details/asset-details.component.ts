import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DashboardService } from '../../services/dashboard.service';
import { Asset } from '../../models/asset.model';
import { TelemetryPoint } from '../../models/telemetry.model';

@Component({
  selector: 'app-asset-details',
  templateUrl: './asset-details.component.html',
  styleUrls: ['./asset-details.component.scss']
})
export class AssetDetailsComponent implements OnInit {
  asset: Asset | null = null;
  telemetryHistory: TelemetryPoint[] = [];
  loading = true;
  assetId: number = 0;
  showEditModal = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dashboardService: DashboardService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.assetId = +params['id'];
      this.loadAssetDetails();
    });
  }

  loadAssetDetails(): void {
    this.loading = true;
    this.dashboardService.getAssets().subscribe({
      next: (assets) => {
        this.asset = assets.find(a => a.id === this.assetId) || null;
        if (this.asset) {
          this.loadTelemetryHistory();
        } else {
          this.loading = false;
        }
      },
      error: (err) => {
        console.error('Error loading asset:', err);
        this.loading = false;
      }
    });
  }

  loadTelemetryHistory(): void {
    this.dashboardService.getTelemetry().subscribe({
      next: (telemetry) => {
        this.telemetryHistory = telemetry.filter(t => t.assetId === this.assetId);
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading telemetry:', err);
        this.loading = false;
      }
    });
  }

  openEditModal(): void {
    this.showEditModal = true;
  }

  closeEditModal(): void {
    this.showEditModal = false;
  }

  saveAsset(assetData: Partial<Asset>): void {
    if (this.asset) {
      this.dashboardService.updateAsset(this.asset.id, assetData).subscribe({
        next: (updated) => {
          this.asset = updated;
          this.closeEditModal();
        },
        error: (err) => {
          console.error('Error updating asset:', err);
          alert('Failed to update asset');
        }
      });
    }
  }

  deleteAsset(): void {
    if (confirm('Are you sure you want to delete this asset? This action cannot be undone.')) {
      this.dashboardService.deleteAsset(this.assetId).subscribe({
        next: () => {
          this.router.navigate(['/assets']);
        },
        error: (err) => {
          console.error('Error deleting asset:', err);
          alert('Failed to delete asset');
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/assets']);
  }

  getStatusClass(): string {
    return this.asset ? this.asset.status.toLowerCase() : '';
  }

  getAverageEnergy(): number {
    if (this.telemetryHistory.length === 0) return 0;
    return this.telemetryHistory.reduce((sum, t) => sum + t.energyUsage, 0) / this.telemetryHistory.length;
  }

  getAverageCarbon(): number {
    if (this.telemetryHistory.length === 0) return 0;
    return this.telemetryHistory.reduce((sum, t) => sum + t.carbonIntensity, 0) / this.telemetryHistory.length;
  }
}

