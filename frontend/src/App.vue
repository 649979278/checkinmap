<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { attractionApi, checkinApi } from './services/api';
import type { Attraction, DistrictStatistics } from './types';

const attractions = ref<Attraction[]>([]);
const statistics = ref<DistrictStatistics[]>([]);
const selectedDistrict = ref<string>('');
const loading = ref(false);
const mapReady = ref(false);

// 北京市中心点
const beijingCenter = { lng: 116.407428, lat: 39.90423 };

// 各区中心点和缩放级别
const districtCenters: Record<string, { lng: number; lat: number; zoom: number }> = {
  '东城区': { lng: 116.410, lat: 39.928, zoom: 14 },
  '西城区': { lng: 116.366, lat: 39.914, zoom: 14 },
  '朝阳区': { lng: 116.480, lat: 39.950, zoom: 13 },
  '海淀区': { lng: 116.300, lat: 39.960, zoom: 13 },
  '丰台区': { lng: 116.286, lat: 39.858, zoom: 13 },
  '石景山区': { lng: 116.222, lat: 39.906, zoom: 14 }
};

let map: any = null;
let markers: any[] = [];

const districtList = ['东城区', '西城区', '朝阳区', '海淀区', '丰台区', '石景山区'];

const filteredAttractions = computed(() => {
  if (!selectedDistrict.value) {
    return attractions.value;
  }
  return attractions.value.filter(a => a.district === selectedDistrict.value);
});

const getCategoryIcon = (category: string): string => {
  const icons: Record<string, string> = {
    park: '🌳',
    monument: '🏛️',
    museum: '🎨'
  };
  return icons[category] || '📍';
};

const getCategoryLabel = (category: string): string => {
  const labels: Record<string, string> = {
    park: '公园',
    monument: '名胜景点',
    museum: '博物馆'
  };
  return labels[category] || category;
};

const initMap = async () => {
  return new Promise<void>((resolve) => {
    const checkLeaflet = setInterval(() => {
      const L = (window as any).L;
      if (L && L.map) {
        clearInterval(checkLeaflet);
        
        // 创建地图实例
        map = L.map('map-container').setView([beijingCenter.lat, beijingCenter.lng], 11);
        
        // 添加高德地图瓦片图层（无需Key，仅用于展示）
        L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
          subdomains: ['1', '2', '3', '4'],
          attribution: '&copy; 高德地图'
        }).addTo(map);
        
        mapReady.value = true;
        console.log('地图初始化完成');
        resolve();
      }
    }, 100);

    // 加载Leaflet库
    if (!(window as any).L) {
      const link = document.createElement('link');
      link.rel = 'stylesheet';
      link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css';
      document.head.appendChild(link);
      
      const script = document.createElement('script');
      script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';
      script.onload = () => {
        console.log('Leaflet加载完成');
      };
      document.head.appendChild(script);
    }

    setTimeout(() => {
      clearInterval(checkLeaflet);
      if (!mapReady.value) {
        console.log('地图初始化超时');
        resolve();
      }
    }, 10000);
  });
};

// 切换地图视角到指定区域
const flyToDistrict = (district: string) => {
  if (!map || !mapReady.value) return;
  
  if (district && districtCenters[district]) {
    const center = districtCenters[district];
    map.flyTo([center.lat, center.lng], center.zoom, {
      duration: 1.5
    });
  } else {
    // 返回北京市全景
    map.flyTo([beijingCenter.lat, beijingCenter.lng], 11, {
      duration: 1.5
    });
  }
};

const createMarker = (attraction: Attraction) => {
  if (!mapReady.value || !map) return null;
  
  const L = (window as any).L;
  if (!L) return null;
  
  try {
    // 已打卡显示小狗头像，未打卡显示分类图标
    const markerIcon = attraction.checked ? '🐕' : getCategoryIcon(attraction.category);
    const iconHtml = `
      <div style="
        font-size: 28px; 
        filter: ${attraction.checked ? 'drop-shadow(0 0 10px #FFD700)' : 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))'}; 
        transform: ${attraction.checked ? 'scale(1.3)' : 'scale(1)'};
        transition: all 0.3s ease;
        cursor: pointer;
      ">${markerIcon}</div>
      <div style="
        background: ${attraction.checked ? '#4CAF50' : 'rgba(102, 126, 234, 0.9)'}; 
        color: white; 
        padding: 4px 8px; 
        border-radius: 12px; 
        font-size: 11px; 
        white-space: nowrap;
        margin-top: 4px;
        box-shadow: 0 2px 4px rgba(0,0,0,0.2);
        font-weight: 500;
      ">${attraction.name}</div>
    `;
    
    const customIcon = L.divIcon({
      html: iconHtml,
      className: 'custom-marker',
      iconSize: [100, 60],
      iconAnchor: [50, 30]
    });
    
    const marker = L.marker([attraction.latitude, attraction.longitude], { icon: customIcon });
    
    const popupContent = `
      <div style="padding: 12px; min-width: 200px; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;">
        <div style="display: flex; align-items: center; margin-bottom: 12px;">
          <span style="font-size: 28px; margin-right: 8px;">${attraction.checked ? '🐕' : getCategoryIcon(attraction.category)}</span>
          <h3 style="margin: 0; font-size: 16px; color: #333; font-weight: 600;">${attraction.name}</h3>
        </div>
        <p style="margin: 4px 0; color: #666; font-size: 13px;">
          <span style="display: inline-block; padding: 3px 10px; background: ${attraction.checked ? '#e8f5e9' : '#f0f0f0'}; border-radius: 12px; margin-right: 8px; font-size: 12px; color: ${attraction.checked ? '#4CAF50' : '#666'};">${attraction.checked ? '✓ 已打卡' : getCategoryLabel(attraction.category)}</span>
          <span style="color: #999;">${attraction.district}</span>
        </p>
        <p style="margin: 8px 0; color: #999; font-size: 12px; line-height: 1.5;">${attraction.address}</p>
        <p style="margin: 8px 0; color: #666; font-size: 13px; line-height: 1.6;">${attraction.description}</p>
        <button 
          id="btn-${attraction.id}"
          style="width: 100%; padding: 12px; margin-top: 12px; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; font-weight: 600; transition: all 0.3s; ${attraction.checked ? 'background: linear-gradient(135deg, #ff6b6b, #ff5252); color: white;' : 'background: linear-gradient(135deg, #667eea, #764ba2); color: white;'} box-shadow: 0 4px 6px rgba(0,0,0,0.1);"
          onmouseover="this.style.transform='translateY(-2px)'; this.style.boxShadow='0 6px 12px rgba(0,0,0,0.15)';"
          onmouseout="this.style.transform='translateY(0)'; this.style.boxShadow='0 4px 6px rgba(0,0,0,0.1)';"
        >
          ${attraction.checked ? '💔 取消打卡' : '📍 我要打卡'}
        </button>
      </div>
    `;
    
    marker.bindPopup(popupContent, {
      maxWidth: 300,
      className: 'custom-popup'
    });
    
    marker.on('popupopen', () => {
      setTimeout(() => {
        const btn = document.getElementById(`btn-${attraction.id}`);
        if (btn) {
          btn.onclick = () => handleCheckin(attraction);
        }
      }, 100);
    });
    
    return marker;
  } catch (e) {
    console.error('创建标记点失败:', e);
    return null;
  }
};

const updateMarkers = () => {
  if (!map || !mapReady.value) return;
  
  try {
    // 清除现有标记
    markers.forEach(marker => map.removeLayer(marker));
    markers = [];
    
    filteredAttractions.value.forEach(attraction => {
      const marker = createMarker(attraction);
      if (marker) {
        markers.push(marker);
        marker.addTo(map);
      }
    });
  } catch (e) {
    console.error('更新标记点失败:', e);
  }
};

const loadData = async () => {
  loading.value = true;
  try {
    const [attractionsRes, statisticsRes, checkedRes] = await Promise.all([
      attractionApi.getAllAttractions(),
      checkinApi.getStatistics(),
      checkinApi.getCheckedAttractionIds()
    ]);
    
    const checkedIds = new Set(checkedRes.data);
    attractions.value = attractionsRes.data.map(a => ({
      ...a,
      checked: checkedIds.has(a.id)
    }));
    statistics.value = statisticsRes.data;
  } catch (error) {
    console.error('加载数据失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleCheckin = async (attraction: Attraction) => {
  try {
    if (attraction.checked) {
      await checkinApi.cancelCheckin(attraction.id);
    } else {
      await checkinApi.checkin(attraction.id);
    }
    await loadData();
    updateMarkers();
  } catch (error) {
    console.error('打卡操作失败:', error);
  }
};

// 选择城区
const selectDistrict = (district: string) => {
  selectedDistrict.value = district;
  flyToDistrict(district);
};

// 显示全部（北京市）
const showAll = () => {
  selectedDistrict.value = '';
  flyToDistrict('');
};

const getProgressColor = (progress: number): string => {
  if (progress >= 80) return '#4CAF50';
  if (progress >= 50) return '#FF9800';
  return '#2196F3';
};

const getDistrictStat = (district: string) => {
  return statistics.value.find(s => s.district === district) || {
    district,
    totalAttractions: 0,
    checkedCount: 0,
    progress: 0
  };
};

// 计算总进度
const totalProgress = computed(() => {
  const total = attractions.value.length;
  const checked = attractions.value.filter(a => a.checked).length;
  return total > 0 ? Math.round((checked / total) * 100) : 0;
});

onMounted(async () => {
  await loadData();
  await initMap();
  updateMarkers();
});

watch(selectedDistrict, () => {
  updateMarkers();
});
</script>

<template>
  <div class="app-container">
    <div class="map-section">
      <div id="map-container" class="map-container"></div>
    </div>
    
    <div class="sidebar">
      <div class="sidebar-header">
        <h1>北京城六区景点打卡</h1>
        <p>探索北京 · 记录足迹</p>
        <div class="total-progress">
          <span>总进度: {{ totalProgress }}%</span>
          <div class="total-progress-bar">
            <div class="total-progress-fill" :style="{ width: totalProgress + '%' }"></div>
          </div>
        </div>
      </div>
      
      <div class="district-list">
        <div class="district-header">
          <h2>探索进度</h2>
          <button 
            class="all-btn"
            :class="{ active: selectedDistrict === '' }"
            @click="showAll"
          >
            全部
          </button>
        </div>
        <div 
          v-for="district in districtList" 
          :key="district"
          class="district-item"
          :class="{ active: selectedDistrict === district }"
          @click="selectDistrict(district)"
        >
          <div class="district-info">
            <span class="district-name">{{ district }}</span>
            <span class="district-count">
              {{ getDistrictStat(district).checkedCount }} / {{ getDistrictStat(district).totalAttractions }}
            </span>
          </div>
          <div class="progress-bar">
            <div 
              class="progress-fill"
              :style="{ 
                width: getDistrictStat(district).progress + '%',
                background: getProgressColor(getDistrictStat(district).progress)
              }"
            ></div>
          </div>
          <span class="progress-text">{{ getDistrictStat(district).progress }}%</span>
        </div>
      </div>
      
      <div class="attraction-list">
        <h2>{{ selectedDistrict ? selectedDistrict + '景点' : '全部景点' }}</h2>
        <div v-if="loading" class="loading">加载中...</div>
        <div 
          v-for="attraction in filteredAttractions" 
          :key="attraction.id"
          class="attraction-item"
          :class="{ checked: attraction.checked }"
        >
          <div class="attraction-icon">{{ attraction.checked ? '🐕' : getCategoryIcon(attraction.category) }}</div>
          <div class="attraction-info">
            <h3>{{ attraction.name }}</h3>
            <p>{{ getCategoryLabel(attraction.category) }} · {{ attraction.district }}</p>
          </div>
          <button 
            class="checkin-btn"
            :class="{ checked: attraction.checked }"
            @click="handleCheckin(attraction)"
          >
            {{ attraction.checked ? '已打卡' : '打卡' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  background: #f5f7fa;
}

.map-section {
  flex: 1;
  position: relative;
}

.map-container {
  width: 100%;
  height: 100%;
}

.sidebar {
  width: 380px;
  background: white;
  display: flex;
  flex-direction: column;
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.sidebar-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.sidebar-header h1 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
}

.sidebar-header p {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 12px;
}

.total-progress {
  margin-top: 8px;
}

.total-progress span {
  font-size: 13px;
  font-weight: 500;
}

.total-progress-bar {
  height: 8px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  margin-top: 6px;
  overflow: hidden;
}

.total-progress-fill {
  height: 100%;
  background: #4CAF50;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.district-list {
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.district-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.district-list h2,
.attraction-list h2 {
  font-size: 14px;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.all-btn {
  padding: 6px 16px;
  border: none;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  background: #f0f0f0;
  color: #666;
}

.all-btn:hover {
  background: #e0e0e0;
}

.all-btn.active {
  background: #667eea;
  color: white;
}

.district-item {
  display: grid;
  grid-template-columns: 1fr auto;
  grid-template-rows: auto auto;
  gap: 6px;
  padding: 12px;
  margin-bottom: 8px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.district-item:hover,
.district-item.active {
  background: #e8f4fe;
  transform: translateX(4px);
}

.district-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  grid-column: 1 / -1;
}

.district-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.district-count {
  font-size: 12px;
  color: #999;
}

.progress-bar {
  height: 6px;
  background: #e0e0e0;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: 12px;
  font-weight: 600;
  color: #666;
  text-align: right;
}

.attraction-list {
  flex: 1;
  padding: 16px 20px;
  overflow-y: auto;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #999;
}

.attraction-item {
  display: flex;
  align-items: center;
  padding: 12px;
  margin-bottom: 8px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.2s;
}

.attraction-item:hover {
  background: #f0f0f0;
}

.attraction-item.checked {
  background: #e8f5e9;
  border-left: 3px solid #4CAF50;
}

.attraction-icon {
  font-size: 24px;
  margin-right: 12px;
}

.attraction-info {
  flex: 1;
}

.attraction-info h3 {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.attraction-info p {
  font-size: 12px;
  color: #999;
}

.checkin-btn {
  padding: 6px 16px;
  border: none;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  background: #4CAF50;
  color: white;
}

.checkin-btn:hover {
  transform: scale(1.05);
}

.checkin-btn.checked {
  background: #ff5252;
}

/* 自定义标记点样式 */
:global(.custom-marker) {
  background: transparent !important;
  border: none !important;
}

:global(.custom-popup .leaflet-popup-content-wrapper) {
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  padding: 0;
  overflow: hidden;
}

:global(.custom-popup .leaflet-popup-content) {
  margin: 0;
  padding: 0;
}

:global(.custom-popup .leaflet-popup-tip) {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 已打卡景点卡片样式 */
.attraction-item.checked .attraction-icon {
  animation: bounce 0.5s ease;
}

@keyframes bounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

@media (max-width: 768px) {
  .app-container {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    height: 50%;
  }
}
</style>
