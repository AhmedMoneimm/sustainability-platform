import { Component, Input } from '@angular/core';
import { DashboardSummary } from '../../models/dashboard-summary.model';

@Component({
  selector: 'app-dashboard-overview',
  template: `
    <section class="dashboard-summary" *ngIf="summary">
      <article class="metric-card accent">
        <p class="label">Assets connected</p>
        <p class="value">{{ summary.assetCount }}</p>
        <p class="sub-label">regions monitored</p>
      </article>
      <article class="metric-card">
        <p class="label">Live alerts</p>
        <p class="value">{{ summary.activeAlerts }}</p>
        <p class="sub-label">since last 12h</p>
      </article>
      <article class="metric-card">
        <p class="label">Energy usage</p>
        <p class="value">{{ summary.avgEnergyUsage | number: '1.0-1' }}</p>
        <p class="sub-label">kWh (avg)</p>
      </article>
      <article class="metric-card">
        <p class="label">Energy gap</p>
        <p class="value">{{ summary.energyGap | number: '1.0-1' }}</p>
        <p class="sub-label">vs. asset targets</p>
      </article>
    </section>

    <section class="trend-panel" *ngIf="summary">
      <h3>Recent energy deliveries</h3>
      <div class="trend-row">
        <div
          *ngFor="let point of summary.trend"
          class="trend-step"
        >
          <p>{{ point.label }}</p>
          <div class="trend-meter">
            <span [style.height.%]="normalize(point.value)"></span>
          </div>
          <small>{{ point.value | number: '1.0-1' }} kWh</small>
        </div>
      </div>
    </section>
  `,
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardOverviewComponent {
  @Input() summary?: DashboardSummary;

  normalize(value: number): number {
    return Math.min(Math.max(value / 100, 8), 100);
  }
}

