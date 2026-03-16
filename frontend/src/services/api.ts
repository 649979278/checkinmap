import axios from 'axios';
import type { Attraction, DistrictStatistics, Checkin } from '../types';

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
});

export const attractionApi = {
  /**
   * 获取所有景点
   */
  getAllAttractions: () => api.get<Attraction[]>('/attractions'),
  
  /**
   * 根据ID获取景点
   */
  getAttractionById: (id: number) => api.get<Attraction>(`/attractions/${id}`),
  
  /**
   * 根据区域获取景点
   */
  getAttractionsByDistrict: (district: string) => api.get<Attraction[]>(`/attractions/district/${district}`),
  
  /**
   * 获取所有区域
   */
  getAllDistricts: () => api.get<string[]>('/attractions/districts')
};

export const checkinApi = {
  /**
   * 获取所有打卡记录
   */
  getAllCheckins: () => api.get<Checkin[]>('/checkins'),
  
  /**
   * 获取已打卡的景点ID列表
   */
  getCheckedAttractionIds: () => api.get<number[]>('/checkins/attractions'),
  
  /**
   * 打卡
   */
  checkin: (attractionId: number) => api.post<{ success: boolean; message: string }>('/checkins', { attractionId }),
  
  /**
   * 取消打卡
   */
  cancelCheckin: (attractionId: number) => api.delete<{ success: boolean; message: string }>(`/checkins/${attractionId}`),
  
  /**
   * 获取区域统计数据
   */
  getStatistics: () => api.get<DistrictStatistics[]>('/checkins/statistics'),
  
  /**
   * 检查景点是否已打卡
   */
  isChecked: (attractionId: number) => api.get<{ checked: boolean }>(`/checkins/check/${attractionId}`)
};

export default api;
