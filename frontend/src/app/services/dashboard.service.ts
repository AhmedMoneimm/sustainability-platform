import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DashboardSummary } from '../models/dashboard-summary.model';
import { Asset } from '../models/asset.model';
import { TelemetryPoint } from '../models/telemetry.model';
import { AlertItem } from '../models/alert.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private readonly base = `${environment.apiBaseUrl}`;

  constructor(private http: HttpClient) {}

  getSummary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(`${this.base}/dashboard`);
  }

  getAssets(): Observable<Asset[]> {
    return this.http.get<Asset[]>(`${this.base}/assets`);
  }

  createAsset(asset: Partial<Asset>): Observable<Asset> {
    return this.http.post<Asset>(`${this.base}/assets`, asset);
  }

  updateAsset(id: number, asset: Partial<Asset>): Observable<Asset> {
    return this.http.put<Asset>(`${this.base}/assets/${id}`, asset);
  }

  deleteAsset(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/assets/${id}`);
  }

  getTelemetry(): Observable<TelemetryPoint[]> {
    return this.http.get<TelemetryPoint[]>(`${this.base}/telemetry/recent`);
  }

  createTelemetry(telemetry: { assetId: number; energyUsage: number; carbonIntensity: number }): Observable<TelemetryPoint> {
    return this.http.post<TelemetryPoint>(`${this.base}/telemetry`, telemetry);
  }

  deleteTelemetry(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/telemetry/${id}`);
  }

  getAlerts(): Observable<AlertItem[]> {
    return this.http.get<AlertItem[]>(`${this.base}/alerts`);
  }

  resolveAlert(id: number): Observable<void> {
    return this.http.post<void>(`${this.base}/alerts/${id}/resolve`, {});
  }

  deleteAlert(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/alerts/${id}`);
  }

  exportReport(): Observable<Blob> {
    return this.http.get(`${this.base}/reports/export`, { 
      responseType: 'blob'
    });
  }
}

