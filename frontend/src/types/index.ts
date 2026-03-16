export interface Attraction {
  id: number;
  name: string;
  category: 'park' | 'monument' | 'museum' | 'entertainment';
  district: string;
  latitude: number;
  longitude: number;
  description: string;
  address: string;
  createdAt: string;
  updatedAt: string;
  checked?: boolean;
}

export interface Checkin {
  id: number;
  userId: number;
  attractionId: number;
  checkedAt: string;
}

export interface DistrictStatistics {
  district: string;
  totalAttractions: number;
  checkedCount: number;
  progress: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
}
