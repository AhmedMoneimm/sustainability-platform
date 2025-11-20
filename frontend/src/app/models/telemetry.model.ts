export interface TelemetryPoint {
  id?: number;
  assetId: number;
  assetName: string;
  capturedAt: string;
  energyUsage: number;
  carbonIntensity: number;
}

