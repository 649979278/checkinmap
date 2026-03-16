<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { attractionApi, checkinApi } from './services/api';
import type { Attraction, DistrictStatistics, Checkin } from './types';

const attractions = ref<Attraction[]>([]);
const statistics = ref<DistrictStatistics[]>([]);
const selectedDistrict = ref<string>('');
const loading = ref(false);
const mapReady = ref(false);

// 分页相关
const currentPage = ref(1);
const pageSize = 10;

// Tab 切换: 'all' - 全部景点, 'checked' - 已打卡
const activeTab = ref<'all' | 'checked'>('all');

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

// 根据选中区域和Tab过滤景点
const filteredAttractions = computed(() => {
  let result = attractions.value;
  
  // 按区域过滤
  if (selectedDistrict.value) {
    result = result.filter(a => a.district === selectedDistrict.value);
  }
  
  // 按Tab过滤
  if (activeTab.value === 'checked') {
    result = result.filter(a => a.checked);
  }
  
  return result;
});

// 分页后的景点列表
const paginatedAttractions = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  const end = start + pageSize;
  return filteredAttractions.value.slice(start, end);
});

// 总页数
const totalPages = computed(() => {
  return Math.ceil(filteredAttractions.value.length / pageSize);
});

// 切换页码
const goToPage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
  }
};

// 切换Tab时重置页码
const switchTab = (tab: 'all' | 'checked') => {
  activeTab.value = tab;
  currentPage.value = 1;
};

const getCategoryIcon = (category: string): string => {
  const icons: Record<string, string> = {
    park: '🌳',
    monument: '🏛️',
    museum: '🎨',
    entertainment: '🎢'
  };
  return icons[category] || '📍';
};

const getCategoryLabel = (category: string): string => {
  const labels: Record<string, string> = {
    park: '公园',
    monument: '名胜景点',
    museum: '博物馆',
    entertainment: '亲子乐园'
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
  currentPage.value = 1; // 切换区域时重置页码
  flyToDistrict(district);
};

// 显示全部（北京市）
const showAll = () => {
  selectedDistrict.value = '';
  currentPage.value = 1;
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

// 已打卡数量
const checkedCount = computed(() => {
  return attractions.value.filter(a => a.checked).length;
});

onMounted(async () => {
  await loadData();
  await initMap();
  updateMarkers();
});

watch(selectedDistrict, () => {
  updateMarkers();
});

watch(activeTab, () => {
  updateMarkers();
});
</script>

<template>
  <div class="app-container">
    <!-- 左侧：探索进度 -->
    <div class="left-sidebar">
      <div class="sidebar-header">
        <h1>北京城六区景点打卡</h1>
        <p>探索北京 · 记录足迹</p>
        <div class="total-progress">
          <div class="progress-info">
            <span>总进度</span>
            <span class="progress-percent">{{ totalProgress }}%</span>
          </div>
          <div class="total-progress-bar">
            <div class="total-progress-fill" :style="{ width: totalProgress + '%' }"></div>
          </div>
          <div class="progress-stats">
            <span>{{ checkedCount }} / {{ attractions.length }} 景点</span>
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
    </div>
    
    <!-- 中间：地图 -->
    <div class="map-section">
      <div id="map-container" class="map-container"></div>
    </div>
    
    <!-- 右侧：景点列表（分页） -->
    <div class="right-sidebar">
      <div class="list-header">
        <div class="tabs">
          <button 
            class="tab-btn"
            :class="{ active: activeTab === 'all' }"
            @click="switchTab('all')"
          >
            全部景点
            <span class="tab-count">{{ selectedDistrict ? filteredAttractions.length : attractions.length }}</span>
          </button>
          <button 
            class="tab-btn"
            :class="{ active: activeTab === 'checked' }"
            @click="switchTab('checked')"
          >
            已打卡
            <span class="tab-count">{{ checkedCount }}</span>
          </button>
        </div>
        <div class="district-filter" v-if="selectedDistrict">
          <span class="filter-tag">
            {{ selectedDistrict }}
            <button class="clear-filter" @click="showAll">×</button>
          </span>
        </div>
      </div>
      
      <div class="attraction-list">
        <div v-if="loading" class="loading">加载中...</div>
        <div v-else-if="paginatedAttractions.length === 0" class="empty-state">
          <span class="empty-icon">📍</span>
          <p>暂无景点数据</p>
        </div>
        <div 
          v-for="attraction in paginatedAttractions" 
          :key="attraction.id"
          class="attraction-item"
          :class="{ checked: attraction.checked }"
        >
          <div class="attraction-icon">{{ attraction.checked ? '🐕' : getCategoryIcon(attraction.category) }}</div>
          <div class="attraction-info">
            <h3>{{ attraction.name }}</h3>
            <p class="attraction-meta">
              <span class="category-tag">{{ getCategoryLabel(attraction.category) }}</span>
              <span class="district-tag">{{ attraction.district }}</span>
            </p>
            <p class="attraction-address">{{ attraction.address }}</p>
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
      
      <!-- 分页控件 -->
      <div class="pagination" v-if="totalPages > 1">
        <button 
          class="page-btn" 
          :disabled="currentPage === 1"
          @click="goToPage(currentPage - 1)"
        >
          上一页
        </button>
        <div class="page-numbers">
          <button 
            v-for="page in totalPages" 
            :key="page"
            class="page-number"
            :class="{ active: currentPage === page }"
            @click="goToPage(page)"
          >
            {{ page }}
          </button>
        </div>
        <button 
          class="page-btn" 
          :disabled="currentPage === totalPages"
          @click="goToPage(currentPage + 1)"
        >
          下一页
        </button>
      </div>
      
      <div class="list-footer">
        <span>共 {{ filteredAttractions.length }} 个景点</span>
        <span v-if="totalPages > 1">第 {{ currentPage }} / {{ totalPages }} 页</span>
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

/* 左侧边栏 - 探索进度 */
.left-sidebar {
  width: 320px;
  background: white;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 10;
}

.sidebar-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.sidebar-header h1 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 4px;
}

.sidebar-header p {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 16px;
}

.total-progress {
  margin-top: 8px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.progress-info span {
  font-size: 13px;
  font-weight: 500;
}

.progress-percent {
  font-size: 20px !important;
  font-weight: 700 !important;
}

.total-progress-bar {
  height: 10px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 5px;
  overflow: hidden;
}

.total-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4CAF50, #8BC34A);
  border-radius: 5px;
  transition: width 0.5s ease;
}

.progress-stats {
  margin-top: 8px;
  font-size: 12px;
  opacity: 0.9;
  text-align: right;
}

.district-list {
  flex: 1;
  padding: 16px 20px;
  overflow-y: auto;
}

.district-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.district-list h2 {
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

/* 中间地图区域 */
.map-section {
  flex: 1;
  position: relative;
  min-width: 0;
}

.map-container {
  width: 100%;
  height: 100%;
}

/* 右侧边栏 - 景点列表 */
.right-sidebar {
  width: 400px;
  background: white;
  display: flex;
  flex-direction: column;
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 10;
}

.list-header {
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.tab-btn {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f5f5;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.tab-btn:hover {
  background: #e8e8e8;
}

.tab-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.tab-count {
  font-size: 11px;
  padding: 2px 8px;
  background: rgba(255,255,255,0.3);
  border-radius: 10px;
}

.district-filter {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: #e8f4fe;
  color: #667eea;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
}

.clear-filter {
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
  cursor: pointer;
  font-size: 12px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-filter:hover {
  background: rgba(102, 126, 234, 0.3);
}

.attraction-list {
  flex: 1;
  padding: 16px 20px;
  overflow-y: auto;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #999;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 14px;
}

.attraction-item {
  display: flex;
  align-items: flex-start;
  padding: 14px;
  margin-bottom: 10px;
  background: #f8f9fa;
  border-radius: 10px;
  transition: all 0.2s;
  border-left: 3px solid transparent;
}

.attraction-item:hover {
  background: #f0f0f0;
  transform: translateX(2px);
}

.attraction-item.checked {
  background: #e8f5e9;
  border-left-color: #4CAF50;
}

.attraction-icon {
  font-size: 28px;
  margin-right: 12px;
  flex-shrink: 0;
}

.attraction-info {
  flex: 1;
  min-width: 0;
}

.attraction-info h3 {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.attraction-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.category-tag,
.district-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.category-tag {
  background: #e8f4fe;
  color: #667eea;
}

.district-tag {
  background: #f0f0f0;
  color: #666;
}

.attraction-address {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.checkin-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  flex-shrink: 0;
  margin-left: 8px;
}

.checkin-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.checkin-btn.checked {
  background: #e0e0e0;
  color: #666;
}

.checkin-btn.checked:hover {
  background: #ff5252;
  color: white;
  box-shadow: 0 4px 12px rgba(255, 82, 82, 0.4);
}

/* 分页样式 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid #eee;
}

.page-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f5f5;
  color: #666;
}

.page-btn:hover:not(:disabled) {
  background: #e8e8e8;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 6px;
}

.page-number {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f5f5;
  color: #666;
}

.page-number:hover {
  background: #e8e8e8;
}

.page-number.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.list-footer {
  display: flex;
  justify-content: space-between;
  padding: 10px 20px;
  background: #f8f9fa;
  font-size: 12px;
  color: #999;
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

/* 响应式布局 */
@media (max-width: 1200px) {
  .left-sidebar {
    width: 280px;
  }
  .right-sidebar {
    width: 350px;
  }
}

@media (max-width: 992px) {
  .app-container {
    flex-direction: column;
  }
  
  .left-sidebar,
  .right-sidebar {
    width: 100%;
    height: auto;
    max-height: 40vh;
  }
  
  .map-section {
    height: 50vh;
    order: -1;
  }
}
</style>
