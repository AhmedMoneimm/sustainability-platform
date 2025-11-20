export interface KpiPoint {
  label: string;
  value: number;
}

export interface DashboardSummary {
  assetCount: number;
  activeAlerts: number;
  avgEnergyUsage: number;
  avgCarbonIntensity: number;
  energyGap: number;
  trend: KpiPoint[];
}

