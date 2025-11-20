import { Component, Input } from '@angular/core';
import { AlertItem } from '../../models/alert.model';

@Component({
  selector: 'app-alert-timeline',
  template: `
    <section class="alert-area">
      <div class="header">
        <h3>Active alerts</h3>
        <p>Actionable context for operations.</p>
      </div>
      <ul>
        <li *ngFor="let alert of alerts" [class.resolved]="alert.resolved">
          <div class="top-row">
            <span class="severity" [class]="alert.severity.toLowerCase()">
              {{ alert.severity }}
            </span>
            <time>{{ alert.createdAt | date:'shortTime' }}</time>
          </div>
          <p class="asset">{{ alert.assetName }}</p>
          <p class="message">{{ alert.message }}</p>
        </li>
      </ul>
    </section>
  `,
  styleUrls: ['./alert-timeline.component.scss']
})
export class AlertTimelineComponent {
  @Input() alerts: AlertItem[] = [];
}

