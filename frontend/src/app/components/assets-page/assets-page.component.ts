import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { Asset } from '../../models/asset.model';

@Component({
  selector: 'app-assets-page',
  templateUrl: './assets-page.component.html',
  styleUrls: ['./assets-page.component.scss']
})
export class AssetsPageComponent implements OnInit {
  assets: Asset[] = [];
  loading = true;
  searchTerm = '';
  filterStatus: string = 'all';
  showModal = false;
  selectedAsset: Asset | null = null;

  constructor(private dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.loadAssets();
  }

  loadAssets(): void {
    this.loading = true;
    this.dashboardService.getAssets().subscribe({
      next: (data) => {
        this.assets = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading assets:', err);
        this.loading = false;
      }
    });
  }

  get filteredAssets(): Asset[] {
    return this.assets.filter(asset => {
      const matchesSearch = !this.searchTerm || 
        asset.name.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        asset.region.toLowerCase().includes(this.searchTerm.toLowerCase());
      
      const matchesStatus = this.filterStatus === 'all' || 
        asset.status === this.filterStatus;
      
      return matchesSearch && matchesStatus;
    });
  }

  getStatusClass(status: string): string {
    return status.toLowerCase();
  }

  openAddModal(): void {
    this.selectedAsset = null;
    this.showModal = true;
  }

  openEditModal(asset: Asset): void {
    this.selectedAsset = asset;
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.selectedAsset = null;
  }

  saveAsset(assetData: Partial<Asset>): void {
    if (this.selectedAsset) {
      // Update existing asset
      this.dashboardService.updateAsset(this.selectedAsset.id, assetData).subscribe({
        next: (updated) => {
          const index = this.assets.findIndex(a => a.id === updated.id);
          if (index !== -1) {
            this.assets[index] = updated;
          }
          this.closeModal();
        },
        error: (err) => {
          console.error('Error updating asset:', err);
          alert('Failed to update asset');
        }
      });
    } else {
      // Create new asset
      this.dashboardService.createAsset(assetData).subscribe({
        next: (created) => {
          this.assets.push(created);
          this.closeModal();
        },
        error: (err) => {
          console.error('Error creating asset:', err);
          alert('Failed to create asset');
        }
      });
    }
  }

  deleteAsset(id: number): void {
    if (confirm('Are you sure you want to delete this asset?')) {
      this.dashboardService.deleteAsset(id).subscribe({
        next: () => {
          this.assets = this.assets.filter(a => a.id !== id);
        },
        error: (err) => {
          console.error('Error deleting asset:', err);
          alert('Failed to delete asset');
        }
      });
    }
  }
}
