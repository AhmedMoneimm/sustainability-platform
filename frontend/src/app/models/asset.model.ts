export interface Asset {
  id: number;
  name: string;
  region: string;
  status: 'OPTIMAL' | 'WATCH' | 'CRITICAL';
  energyTarget: number;
}

