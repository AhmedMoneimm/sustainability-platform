export interface AlertItem {
  id: number;
  assetName: string;
  message: string;
  severity: 'INFO' | 'WARNING' | 'CRITICAL';
  createdAt: string;
  resolved: boolean;
}

