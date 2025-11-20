import { Component, Input } from '@angular/core';
import { Asset } from '../../models/asset.model';

@Component({
  selector: 'app-asset-map',
  template: `
    <section class="map-card">
      <header>
        <h3>Live asset map</h3>
        <p>Hover to see location health and targets.</p>
      </header>
      <div class="map-grid">
        <div *ngFor="let asset of assets" class="asset-node" [attr.data-status]="asset.status">
          <div class="pin"></div>
          <div class="asset-body">
            <strong>{{ asset.name }}</strong>
            <span>{{ asset.region }}</span>
            <div class="status-row">
              <span>{{ asset.status }}</span>
              <span>{{ asset.energyTarget | number:'1.0-0' }} kWh</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  `,
  styleUrls: ['./asset-map.component.scss']
})
export class AssetMapComponent {
  @Input() assets: Asset[] = [];
}

