<template>
	<view class="page">
		<view v-if="safeAreaTop" :style="{ height: safeAreaTop + 'px' }"></view>
		<view class="header">
			<text class="title">食物</text>
		</view>

		<view class="body">
			<view class="content">
			<swiper
				v-if="foods.length"
				class="swiper"
				:current="currentPage"
				@change="onSwiperChange"
				duration="350"
			>
				<swiper-item
					v-for="(page, pageIndex) in chunkFoods"
					:key="'page-' + pageIndex"
				>
					<view class="grid">
						<view
							class="card"
							v-for="(item, index) in page"
							:key="item.foodName + index + pageIndex"
						>
							<view class="image-wrapper" :class="colorClass(item)">
								<image
									class="image"
									:src="displayImage(item.foodImageUrl)"
									mode="aspectFill"
									@error="() =>
										onImageError(pageIndex * PAGE_SIZE + index)"
								/>
							</view>
							<text class="name" :title="item.foodName">
								{{ item.foodName || "未命名" }}
							</text>
						</view>
					</view>
				</swiper-item>
			</swiper>

			<view v-if="!loading && foods.length === 0" class="empty">
				暂无食物，请稍后重试
			</view>
			<view v-if="errorMsg" class="error">{{ errorMsg }}</view>


			<view class="indicator" v-if="totalPages > 1">
				<text class="page-indicator">
					{{ currentPage + 1 }}/{{ totalPages }}
				</text>
			</view>
			</view>

			<view class="action-wrapper">
				<view class="action-panel">
					<view class="action-btn" @tap="onAddFood">
						<view class="action-icon action-icon-add">+</view>
						<text class="action-text">添加</text>
					</view>
					<view class="action-btn" @tap="onDeleteFood">
						<view class="action-icon action-icon-delete">-</view>
						<text class="action-text">删除</text>
					</view>
					<view class="action-btn" @tap="onSearchFood">
						<view class="action-icon action-icon-search">🔍</view>
						<text class="action-text">查找</text>
					</view>
				</view>
			</view>

		</view>

		<view class="tabbar">
			<view class="tab-item active" @tap="navigateTo('/pages/food/index')">
				<image class="tab-icon" src="/static/food_green.png" mode="aspectFit" />
				<text class="tab-text">食物</text>
			</view>
			<view class="tab-item" @tap="navigateTo('/pages/person/index')">
				<image class="tab-icon" src="/static/person_gray.png" mode="aspectFit" />
				<text class="tab-text">成员</text>
			</view>
			<view class="tab-item" @tap="navigateTo('/pages/recipe/index')">
				<image class="tab-icon" src="/static/recipe_gray.png" mode="aspectFit" />
				<text class="tab-text">食谱</text>
			</view>
			<view class="tab-item" @tap="navigateTo('/pages/home/index')">
				<image class="tab-icon" src="/static/home_gray.png" mode="aspectFit" />
				<text class="tab-text">我的</text>
			</view>
		</view>

		<!-- 查找结果弹窗 -->
		<view v-if="showSearchModal" class="modal-overlay" @tap="closeSearchModal">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">
						分析结果（{{ searchResults.length }}）
					</text>
					<text class="modal-close" @tap="closeSearchModal">✕</text>
				</view>
				<scroll-view scroll-y class="modal-body">
					<view class="result-list">
						<view
							class="result-card"
							v-for="(item, index) in searchResults"
							:key="item.foodName + item.createdTime + index"
						>
							<view class="card-header">
								<text class="food-name">{{ item.foodName || "未命名" }}</text>
							</view>
							<view class="card-content">
								<view class="info-row">
									<text class="info-label">新鲜度</text>
									<text class="info-value freshness-value">{{ item.foodFreshness ?? "-" }}</text>
								</view>
								<view class="info-row">
									<text class="info-label">来源</text>
									<text class="info-value">{{ item.foodSource || "-" }}</text>
								</view>
								<view class="info-row">
									<text class="info-label">成分</text>
									<text class="info-value">{{ item.foodIngredient || "-" }}</text>
								</view>
								<view class="info-row">
									<text class="info-label">放入时间</text>
									<text class="info-value">{{ formatDate(item.createdTime) }}</text>
								</view>
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { onPullDownRefresh } from "@dcloudio/uni-app";
import { getValidToken } from "../utils/auth.js";

const PAGE_SIZE = 6;
const foods = ref([]);
const loading = ref(false);
const errorMsg = ref("");
const currentPage = ref(0);
const searchResults = ref([]);
const showSearchModal = ref(false);
const safeAreaTop = ref(0);
const SAFE_AREA_EXTRA = 28;
const fallbackImage =
	"https://img.alicdn.com/imgextra/i3/O1CN01hQXlEr1PZjO2L1j4v_!!6000000001900-2-tps-120-120.png";
const palette = {
	high: "bg-green",
	medium: "bg-orange",
	low: "bg-red",
};
const resolvedImageCache = new Map();

const BASE_URL =
	import.meta.env?.VITE_BASE_URL ||
	uni.getStorageSync("BASE_URL") ||
	"http://42.194.243.129:8080";
const convertLocalPath = (sanitized) => {
	const encoded = encodeURI(sanitized);
	if (typeof plus !== "undefined" && plus?.io?.convertLocalFileSystemURL) {
		try {
			const plusPath = plus.io.convertLocalFileSystemURL(sanitized);
			if (plusPath) {
				return plusPath;
			}
		} catch (error) {
			console.warn("convertLocalFileSystemURL fail:", error);
		}
	}
	return `file:///${encoded}`;
};

const normalizeImageUrl = (path) => {
	if (!path) return fallbackImage;
	if (resolvedImageCache.has(path)) return resolvedImageCache.get(path);
	let resolved = path;
	if (/^https?:\/\//i.test(path)) {
		resolved = path;
	} else if (/^file:\/\//i.test(path)) {
		resolved = path;
	} else if (/^[a-zA-Z]:/.test(path)) {
		const sanitized = path.replace(/\\/g, "/");
		resolved = convertLocalPath(sanitized);
	} else {
		resolved = encodeURI(path);
	}
	resolvedImageCache.set(path, resolved);
	return resolved;
};

const displayImage = (path) => normalizeImageUrl(path);

const colorClass = (item) => {
	const value = parseInt(item?.foodFreshness, 10);
	if (value >= 4) return palette.high;
	if (value === 3) return palette.medium;
	return palette.low;
};

const onImageError = (index) => {
	if (foods.value[index]) {
		foods.value[index].foodImageUrl = fallbackImage;
	}
};

const chunkFoods = computed(() => {
	if (!foods.value.length) return [];
	const result = [];
	for (let i = 0; i < foods.value.length; i += PAGE_SIZE) {
		result.push(foods.value.slice(i, i + PAGE_SIZE));
	}
	if (currentPage.value >= result.length) {
		currentPage.value = Math.max(result.length - 1, 0);
	}
	return result;
});

const totalPages = computed(() => chunkFoods.value.length);

const onSwiperChange = (e) => {
	currentPage.value = e.detail.current;
};

// 公共：获取并校验 token
const ensureAuthToken = () => {
	const authToken = getValidToken();
	if (!authToken) {
		uni.showToast({
			title: "未登录或登录已过期",
			icon: "none",
		});
		return "";
	}
	return authToken;
};

const uploadFoodImage = (filePath, presetToken) => {
	return new Promise((resolve, reject) => {
		const authToken = presetToken || ensureAuthToken();
		if (!authToken) {
			reject(new Error("token missing"));
			return;
		}
		if (!filePath) {
			uni.showToast({ title: "未获取到图片路径", icon: "none" });
			reject(new Error("empty path"));
			return;
		}
		uni.showLoading({ title: "上传中…" });
		uni.uploadFile({
			url: `${BASE_URL}/food/addFood`,
			filePath,
			name: "foodImage",
			header: {
				Authorization: `Bearer ${authToken}`,
			},
			success: (uploadRes) => {
				let data = {};
				try {
					data = JSON.parse(uploadRes.data || "{}");
				} catch (e) {
					console.warn("解析新增食物响应失败:", e);
				}
				if (data?.code === 0) {
					uni.showToast({ title: "添加成功", icon: "success" });
					fetchFoods();
					resolve(true);
				} else {
					const errorMessage = data?.message || "";
					// 检测是否为"全局异常捕获"错误（非食物图片）
					if (errorMessage.includes("全局异常捕获")) {
						uni.showModal({
							title: "提示",
							content: "这个好像不是食物呢",
							showCancel: false,
							confirmText: "知道了",
						});
					} else {
						uni.showToast({
							title: errorMessage || "添加失败",
							icon: "none",
						});
					}
					resolve(false);
				}
			},
			fail: () => {
				uni.showToast({ title: "网络异常，添加失败", icon: "none" });
				reject(new Error("upload fail"));
			},
			complete: () => {
				uni.hideLoading();
			},
		});
	});
};

// 增加食物：选择图片并上传
const onAddFood = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.chooseImage({
		count: 1,
		sizeType: ["compressed"],
		sourceType: ["album", "camera"],
		success: (chooseRes) => {
			const filePath = chooseRes.tempFilePaths?.[0];
			if (!filePath) return;
			uploadFoodImage(filePath, authToken).catch(() => {});
		},
	});
};


// 删除食物：输入名称后调用删除接口
const onDeleteFood = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.showModal({
		title: "删除食物",
		editable: true,
		placeholderText: "请输入要删除的食物名称",
		success: (res) => {
			if (!res.confirm) return;
			const foodName = (res.content || "").trim();
			if (!foodName) {
				uni.showToast({ title: "食物名称不能为空", icon: "none" });
				return;
			}
			uni.showLoading({ title: "删除中…" });
			uni.request({
				url: `${BASE_URL}/food/deleteFood`,
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				data: { foodName },
				success: ({ data }) => {
					if (data?.code === 0) {
						uni.showToast({ title: "删除成功", icon: "success" });
						fetchFoods();
					} else {
						uni.showToast({
							title: data?.message || "删除失败",
							icon: "none",
						});
					}
				},
				fail: () => {
					uni.showToast({ title: "网络异常，删除失败", icon: "none" });
				},
				complete: () => {
					uni.hideLoading();
				},
			});
		},
	});
};

// 查找食物：输入名称后调用查询接口
const onSearchFood = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.showModal({
		title: "查找食物",
		editable: true,
		placeholderText: "请输入要查找的食物名称",
		success: (res) => {
			if (!res.confirm) return;
			const foodName = (res.content || "").trim();
			if (!foodName) {
				uni.showToast({ title: "食物名称不能为空", icon: "none" });
				return;
			}
			uni.showLoading({ title: "查询中…" });
			uni.request({
				url: `${BASE_URL}/food/getSomeFoods`,
				// 说明：在 uni.request 中，GET 请求通常不会携带 JSON body，
				// 会被转成 query 参数，Spring 后端拿不到 @RequestBody。
				// 因此这里改为 POST，并保持与接口 DTO 一致的 JSON 体。
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				// 按接口文档示例，使用 body 传入 JSON
				data: { foodName },
				success: ({ data }) => {
					if (data?.code === 0) {
						const list = Array.isArray(data.data) ? data.data : [];
						searchResults.value = list;
						if (!list.length) {
							uni.showToast({
								title: "未找到相关食物",
								icon: "none",
							});
							showSearchModal.value = false;
						} else {
							showSearchModal.value = true;
						}
					} else {
						uni.showToast({
							title: data?.message || "查询失败",
							icon: "none",
						});
						showSearchModal.value = false;
					}
				},
				fail: () => {
					uni.showToast({ title: "网络异常，查询失败", icon: "none" });
				},
				complete: () => {
					uni.hideLoading();
				},
			});
		},
	});
};

const formatDate = (value) => {
	if (!value) return "-";
	const date = new Date(value);
	if (Number.isNaN(date.getTime())) {
		return value;
	}
	const pad = (num) => String(num).padStart(2, "0");
	const yyyy = date.getFullYear();
	const mm = pad(date.getMonth() + 1);
	const dd = pad(date.getDate());
	const hh = pad(date.getHours());
	const min = pad(date.getMinutes());
	const ss = pad(date.getSeconds());
	return `${yyyy}.${mm}.${dd} ${hh}:${min}:${ss}`;
};

const clearSearchResults = () => {
	searchResults.value = [];
	showSearchModal.value = false;
};

const closeSearchModal = () => {
	showSearchModal.value = false;
};

const fetchFoods = () => {
	if (!BASE_URL) {
		errorMsg.value = "未设置接口地址，请先配置 BASE_URL";
		return;
	}
	const authToken = getValidToken();
	if (!authToken) {
		errorMsg.value = "未登录或登录已过期，请先登录";
		foods.value = [];
		currentPage.value = 0;
		uni.stopPullDownRefresh();
		return;
	}
	loading.value = true;
	errorMsg.value = "";
	uni.request({
		url: `${BASE_URL}/food/getAllFoods`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: (res) => {
			const { data } = res;
			if (data?.code === 0) {
				foods.value = Array.isArray(data.data) ? data.data : [];
				currentPage.value = 0;
			} else {
				errorMsg.value = data?.message || "获取食物失败";
			}
		},
		fail: () => {
			errorMsg.value = "网络异常，无法获取食物信息";
		},
		complete: () => {
			loading.value = false;
			uni.stopPullDownRefresh();
		},
	});
};

const navigateTo = (url) => {
	const pages = getCurrentPages();
	const currentPage = pages[pages.length - 1];
	const currentRoute = '/' + currentPage.route;
	
	if (currentRoute !== url) {
		uni.redirectTo({
			url: url,
			fail: () => {
				uni.reLaunch({ url: url });
			}
		});
	}
};

const adjustForSafeArea = () => {
	try {
		const systemInfo =
			typeof uni !== "undefined" && uni.getSystemInfoSync
				? uni.getSystemInfoSync()
				: null;
		if (systemInfo) {
			const insetTop =
				systemInfo.safeAreaInsets?.top ??
				systemInfo.safeArea?.top ??
				systemInfo.statusBarHeight ??
				0;
			safeAreaTop.value = insetTop + SAFE_AREA_EXTRA;
			return;
		}
	} catch (error) {
		console.warn("获取状态栏高度失败:", error);
	}
	safeAreaTop.value = SAFE_AREA_EXTRA;
};

onMounted(() => {
	adjustForSafeArea();
});

onMounted(fetchFoods);

onPullDownRefresh(() => {
	fetchFoods();
});
</script>

<style scoped>
.page {
	min-height: 20vh;
	background: #b8f0ef;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 10rpx 0 20rpx;
	box-sizing: border-box;
}

.header {
	background: #fff;
	width: 260rpx;
	height: 80rpx;
	border-radius: 80rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.08);
	margin-bottom: 20rpx;
}

.title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.body {
	flex: 1;
	width: 100%;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 10rpx;
	padding-bottom: 150rpx;
	box-sizing: border-box;
}

.content {
	width: 650rpx;
	background: #fff;
	border-radius: 32rpx;
	padding: 25rpx 40rpx 10rpx;
	box-sizing: border-box;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
	min-height: 1050rpx;
}

.swiper {
	width: 100%;
	height: 930rpx;
}

.grid {
	display: flex;
	flex-wrap: wrap;
	justify-content: space-between;
	row-gap: 40rpx;
	padding-bottom: 60rpx;
	min-height: 700rpx;
	box-sizing: border-box;
}

.card {
	width: 45%;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 16rpx;
	padding-bottom: 16rpx;
	min-height: 280rpx;
	box-sizing: border-box;
}

.image-wrapper {
	width: 200rpx;
	height: 200rpx;
	border-radius: 36rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 20rpx;
	box-sizing: border-box;
}

.bg-green {
	background: #7dc65e;
}

.bg-orange {
	background: #f4b634;
}

.bg-red {
	background: #f26a4f;
}

.image {
	width: 100%;
	height: 100%;
	border-radius: 24rpx;
	background: #fff;
}

.name {
	font-size: 30rpx;
	color: #333;
	margin-top: 12rpx;
	min-height: 44rpx;
	line-height: 44rpx;
	text-align: center;
	width: 100%;
	font-weight: 500;
}

.empty,
.error {
	text-align: center;
	margin-top: 30rpx;
	color: #888;
}

.error {
	color: #f44336;
}

.indicator {
	margin-top: 5rpx;
	padding-top: 5rpx;
	display: flex;
	justify-content: center;
	align-items: center;
	border-top: 1rpx solid rgba(0, 0, 0, 0.06);
}

.page-indicator {
	font-size: 26rpx;
	color: #999;
	font-weight: 400;
}

.action-wrapper {
	width: 620rpx;
	background: #fff;
	border-radius: 32rpx;
	padding: 24rpx 36rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
	margin-top: auto;
}

.action-panel {
	display: flex;
	gap: 24rpx;
}

.action-btn {
	flex: 1;
	background: #f2fbff;
	border-radius: 28rpx;
	padding: 16rpx 0;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8rpx;
	box-shadow: 0 10rpx 20rpx rgba(0, 0, 0, 0.05);
}

.action-icon {
	width: 90rpx;
	height: 90rpx;
	border-radius: 50%;
	border: 5rpx solid #a7e1de;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 42rpx;
	color: #4aa992;
	background: #fff;
}

.action-icon-delete {
	color: #f26a4f;
}

.action-icon-search {
	font-size: 36rpx;
	color: #6a90c1;
}

.action-text {
	font-size: 26rpx;
	color: #455d57;
}

/* 弹窗样式 */
.modal-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
}

.modal-content {
	width: 680rpx;
	max-height: 80vh;
	background: #fff;
	border-radius: 32rpx;
	display: flex;
	flex-direction: column;
	overflow: hidden;
}

.modal-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 32rpx 30rpx;
	border-bottom: 2rpx solid rgba(74, 169, 146, 0.15);
	background: linear-gradient(135deg, #f8fffb 0%, #ffffff 100%);
}

.modal-title {
	font-size: 34rpx;
	font-weight: 600;
	color: #2f4040;
}

.modal-close {
	font-size: 38rpx;
	color: #999;
	width: 56rpx;
	height: 56rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	transition: all 0.3s;
}

.modal-close:active {
	background: rgba(0, 0, 0, 0.05);
	color: #666;
}

.modal-body {
	flex: 1;
	padding: 30rpx 30rpx 30rpx 30rpx;
	max-height: 60vh;
	overflow: hidden;
	box-sizing: border-box;
}

.result-list {
	width: 100%;
	display: flex;
	flex-direction: column;
	gap: 24rpx;
	padding-bottom: 30rpx;
	margin-bottom: 0;
	box-sizing: border-box;
	min-height: 100%;
}

.result-card {
	background: #ffffff;
	border-radius: 28rpx;
	border: 2rpx solid rgba(74, 169, 146, 0.2);
	overflow: hidden;
	box-shadow: 0 8rpx 24rpx rgba(74, 169, 146, 0.12);
	transition: all 0.3s ease;
}

.result-card:last-child {
	margin-bottom: 30rpx;
}

.result-card:active {
	transform: translateY(2rpx);
	box-shadow: 0 4rpx 16rpx rgba(74, 169, 146, 0.15);
}

.card-header {
	background: linear-gradient(135deg, rgba(74, 169, 146, 0.2) 0%, rgba(74, 169, 146, 0.1) 100%);
	padding: 28rpx 32rpx;
	border-bottom: 2rpx solid rgba(74, 169, 146, 0.25);
	text-align: center;
}

.food-name {
	font-size: 38rpx;
	font-weight: 700;
	color: #1d4e42;
	line-height: 1.4;
	letter-spacing: 1rpx;
}

.card-content {
	padding: 28rpx 32rpx;
	display: flex;
	flex-direction: column;
	gap: 0;
	background: #f8fffb;
}

.info-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 20rpx 0;
	border-bottom: 1rpx solid rgba(74, 169, 146, 0.15);
	min-height: 60rpx;
}

.info-row:last-child {
	border-bottom: none;
}

.info-label {
	font-size: 30rpx;
	font-weight: 600;
	color: #4aa992;
	min-width: 180rpx;
	line-height: 1.5;
	letter-spacing: 0.5rpx;
}

.info-value {
	font-size: 30rpx;
	color: #2f4040;
	text-align: right;
	flex: 1;
	line-height: 1.5;
	word-break: break-word;
	overflow-wrap: break-word;
	font-weight: 400;
}

.freshness-value {
	font-weight: 700;
	color: #4aa992;
	font-size: 36rpx;
	letter-spacing: 1rpx;
}

.tabbar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	height: 120rpx;
	background: #fff;
	display: flex;
	justify-content: space-around;
	align-items: center;
	box-shadow: 0 -6rpx 20rpx rgba(0, 0, 0, 0.08);
	padding-bottom: env(safe-area-inset-bottom);
	z-index: 100;
}

.tab-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	padding: 10rpx 0;
}

.tab-icon {
	width: 48rpx;
	height: 48rpx;
}

.tab-text {
	font-size: 22rpx;
	color: #999;
}

.tab-item.active .tab-text {
	color: #4aa992;
	font-weight: 600;
}

</style>