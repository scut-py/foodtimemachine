<template>
	<view class="page">
		<view v-if="safeAreaTop" :style="{ height: safeAreaTop + 'px' }"></view>
		<view class="header">
			<text class="title">食谱管理</text>
		</view>

		<view class="body">
			<view class="content">
				<!-- 食谱分页展示 -->
				<view v-if="recipes.length" class="recipe-container">
					<swiper
						class="recipe-swiper"
						:current="currentIndex"
						@change="onSwiperChange"
						:circular="false"
					>
						<swiper-item
							v-for="(recipe, index) in recipes"
							:key="`recipe-${index}`"
							class="swiper-item"
						>
							<view class="recipe-card">
								<view class="recipe-header">
									<text class="recipe-name">{{ recipe.recipeName }}</text>
									<view
										v-if="isGeneratedRecipe"
										class="star-btn"
										@tap="onStarRecipe(recipe)"
									>
										<text class="star-icon">⭐</text>
									</view>
								</view>
								<view class="recipe-section">
									<text class="section-label">食材：</text>
									<text class="section-content">{{ recipe.recipeFoods }}</text>
								</view>
								<view class="recipe-section">
									<text class="section-label">适用人员：</text>
									<text class="section-content">{{ recipe.recipePersons }}</text>
								</view>
								<view class="recipe-section steps-section">
									<text class="section-label">制作步骤：</text>
									<view v-if="formatSteps(recipe.recipeSteps).length" class="steps-list">
										<view
											class="step-item"
											v-for="(step, stepIndex) in formatSteps(recipe.recipeSteps)"
											:key="`step-${stepIndex}`"
										>
											<text class="step-index">{{ stepIndex + 1 }}.</text>
											<text class="step-content">{{ step }}</text>
										</view>
									</view>
									<text v-else class="section-content steps-content">
										{{ recipe.recipeSteps || "暂无步骤信息" }}
									</text>
								</view>
								<view
									v-if="isGeneratedRecipe"
									class="back-btn-container"
								>
									<view class="back-btn" @tap="onBackToList">←</view>
								</view>
								
							</view>
						</swiper-item>
					</swiper>
					<view class="page-indicator">
						<text class="page-text">
							{{ currentIndex + 1 }} / {{ recipes.length }}
						</text>
					</view>
					
				</view>

				<view v-else-if="!loading" class="empty">
					暂无食谱，请生成或添加
				</view>

				<view v-if="errorMsg" class="error">
					{{ errorMsg }}
				</view>
			</view>




			<view class="action-wrapper">
				<view class="action-panel">
					<view class="action-btn" @tap="onGenerateRecipe">
						<view class="action-icon action-icon-generate">✨</view>
						<text class="action-text">生成食谱</text>
					</view>
					<view class="action-btn" @tap="onDeleteRecipe">
						<view class="action-icon action-icon-delete">🗑️</view>
						<text class="action-text">删除食谱</text>
					</view>
				</view>
			</view>
		</view>

		<view class="tabbar">
			<view class="tab-item" @tap="navigateTo('/pages/food/index')">
				<image class="tab-icon" src="/static/food_gray.png" mode="aspectFit" />
				<text class="tab-text">食物</text>
			</view>
			<view class="tab-item" @tap="navigateTo('/pages/person/index')">
				<image class="tab-icon" src="/static/person_gray.png" mode="aspectFit" />
				<text class="tab-text">成员</text>
			</view>
			<view class="tab-item active" @tap="navigateTo('/pages/recipe/index')">
				<image class="tab-icon" src="/static/recipe_green.png" mode="aspectFit" />
				<text class="tab-text">食谱</text>
			</view>
			<view class="tab-item" @tap="navigateTo('/pages/home/index')">
				<image class="tab-icon" src="/static/home_gray.png" mode="aspectFit" />
				<text class="tab-text">我的</text>
			</view>
		</view>

		<!-- 生成食谱弹窗 -->
		<view v-if="showGenerateModal" class="modal-overlay" @tap="closeGenerateModal">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">生成食谱</text>
					<text class="modal-close" @tap="closeGenerateModal">✕</text>
				</view>
				<scroll-view scroll-y class="modal-body">
					<!-- 验证错误提示 -->
					<view v-if="validationError" class="validation-error">
						<text class="error-text">{{ validationError }}</text>
					</view>
					
					<view class="modal-section">
						<text class="modal-label">食谱备注：</text>
						<input
							v-model="generateForm.remark"
							
							placeholder="请输入食谱备注（可选）"
						/>
					</view>

					<view class="modal-section">
						<text class="modal-label">选择食物：</text>
						<view class="food-grid">
							<view
								v-for="(food, index) in allFoods"
								:key="`food-${index}`"
								class="food-item"
								:class="{
									selected: selectedFoods.includes(resolveFoodName(food)),
								}"
								@tap="toggleFood(food)"
							>
								<text class="food-text">{{ resolveFoodName(food) }}</text>
							</view>
						</view>
					</view>

					<view class="modal-section">
						<text class="modal-label">选择人员：</text>
						<view class="person-list">
							<view
								v-for="(person, index) in allPersons"
								:key="`person-${index}`"
								class="person-item"
								:class="{ selected: selectedPersons.includes(person) }"
								@tap="togglePerson(person)"
							>
								<text class="person-text">
									{{ person.personName }}，{{ person.personAge }}岁，忌口{{
										person.personFoodCantEat || "无"
									}}
								</text>
							</view>
						</view>
					</view>
				</scroll-view>
				<view class="modal-footer">
					<view class="modal-btn cancel-btn" @tap="closeGenerateModal">取消</view>
					<view class="modal-btn confirm-btn" @tap="confirmGenerate">确认生成</view>
				</view>
			</view>
		</view>

		<view v-if="isGenerating" class="loading-overlay">
			<view class="loading-box">
				<view class="loading-spinner" />
				<text class="loading-text">生成中…</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { onPullDownRefresh } from "@dcloudio/uni-app";
import { getValidToken } from "../utils/auth.js";

const recipes = ref([]);
const loading = ref(false);
const errorMsg = ref("");
const currentIndex = ref(0);
const isGeneratedRecipe = ref(false); // 标记是否为生成的食谱
const safeAreaTop = ref(0);
const SAFE_AREA_EXTRA = 28;
let loadingVisible = false;

// 生成食谱相关
const showGenerateModal = ref(false);
const generateForm = reactive({ remark: "" });
const allFoods = ref([]);
const allPersons = ref([]);
const selectedFoods = ref([]);
const selectedPersons = ref([]);
const isGenerating = ref(false);
const validationError = ref(""); // 验证错误提示

const BASE_URL =
	import.meta.env?.VITE_BASE_URL ||
	uni.getStorageSync("BASE_URL") ||
	"http://42.194.243.129:8080";

const ensureAuthToken = () => {
	const authToken = getValidToken();
	if (!authToken) {
		uni.showToast({
			title: "未登录或登录已过期",
			icon: "none",
		});
	}
	return authToken;
};

// 从生成结果返回并刷新列表
const onBackToList = () => {
	isGeneratedRecipe.value = false;
	fetchRecipes();
};

const openLoading = (title) => {
	if (loadingVisible) return;
	loadingVisible = true;
	uni.showLoading({ title, mask: true });
};

const closeLoading = () => {
	if (!loadingVisible) return;
	loadingVisible = false;
	uni.hideLoading();
};

// 获取所有食谱
const fetchRecipes = () => {
	if (!BASE_URL) {
		errorMsg.value = "未设置接口地址";
		return;
	}
	const authToken = ensureAuthToken();
	if (!authToken) return;

	loading.value = true;
	errorMsg.value = "";
	isGeneratedRecipe.value = false;
	uni.request({
		url: `${BASE_URL}/recipe/getAll`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				recipes.value = Array.isArray(data.data) ? data.data : [];
				currentIndex.value = 0;
			} else {
				errorMsg.value = data?.message || "获取食谱失败";
			}
		},
		fail: () => {
			errorMsg.value = "网络异常，无法获取食谱信息";
		},
		complete: () => {
			loading.value = false;
			uni.stopPullDownRefresh();
		},
	});
};

const resolveFoodName = (food) => {
	if (typeof food === "string") {
		return food;
	}
	return food?.foodName || "";
};

const dedupeFoodsByName = (list = []) => {
	const seen = new Set();
	const result = [];
	list.forEach((item) => {
		const name = resolveFoodName(item);
		if (!name || seen.has(name)) return;
		seen.add(name);
		result.push(item);
	});
	return result;
};

// 获取所有食物名字
const fetchAllFoods = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.request({
		url: `${BASE_URL}/food/getAllFoodsName`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				const list = Array.isArray(data.data) ? data.data : [];
				allFoods.value = dedupeFoodsByName(list);
			} else {
				uni.showToast({
					title: data?.message || "获取食物列表失败",
					icon: "none",
				});
			}
		},
		fail: () => {
			uni.showToast({ title: "网络异常，无法获取食物列表", icon: "none" });
		},
	});
};

// 获取所有人员
const fetchAllPersons = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.request({
		url: `${BASE_URL}/person/getAll`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				allPersons.value = Array.isArray(data.data) ? data.data : [];
			} else {
				uni.showToast({
					title: data?.message || "获取人员列表失败",
					icon: "none",
				});
			}
		},
		fail: () => {
			uni.showToast({ title: "网络异常，无法获取人员列表", icon: "none" });
		},
	});
};

// 翻页事件
const onSwiperChange = (e) => {
	currentIndex.value = e.detail.current;
};

// 生成食谱
const onGenerateRecipe = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	// 重置表单
	generateForm.remark = "";
	selectedFoods.value = [];
	selectedPersons.value = [];
	validationError.value = ""; // 清除验证错误

	// 获取食物和人员列表
	fetchAllFoods();
	fetchAllPersons();

	showGenerateModal.value = true;
};

// 关闭生成弹窗
const closeGenerateModal = () => {
	showGenerateModal.value = false;
	validationError.value = ""; // 关闭时清除验证错误
};

const toggleFood = (food) => {
	const foodName = resolveFoodName(food);
	if (!foodName) return;

	const index = selectedFoods.value.indexOf(foodName);
	if (index > -1) {
		selectedFoods.value.splice(index, 1);
	} else {
		selectedFoods.value.push(foodName);
	}
	// 清除验证错误
	if (validationError.value && selectedFoods.value.length > 0) {
		validationError.value = "";
	}
};

// 切换人员选择
const togglePerson = (person) => {
	const index = selectedPersons.value.findIndex(
		(p) => p.personName === person.personName
	);
	if (index > -1) {
		selectedPersons.value.splice(index, 1);
	} else {
		selectedPersons.value.push(person);
	}
	// 清除验证错误
	if (validationError.value && selectedPersons.value.length > 0) {
		validationError.value = "";
	}
};

// 确认生成食谱
const confirmGenerate = () => {
	if (selectedFoods.value.length === 0) {
		validationError.value = "请至少选择一个食物";
		return;
	}
	if (selectedPersons.value.length === 0) {
		validationError.value = "请至少选择一个人员";
		return;
	}
	// 验证通过，清除错误信息
	validationError.value = "";

	// 构建 FoodAndPerson 字符串
	const foodStr = selectedFoods.value.join("，");
	const personStr = selectedPersons.value
		.map((p) => {
			let str = p.personName;
			if (p.personAge) {
				str += `，${p.personAge}岁`;
			}
			if (p.personFoodCantEat) {
				str += `，忌口${p.personFoodCantEat}`;
			} else {
				str += `，忌口无`;
			}
			return str;
		})
		.join("，");

	let foodAndPerson = foodStr;
	if (generateForm.remark) {
		foodAndPerson = `${generateForm.remark}，${foodAndPerson}`;
	}
	foodAndPerson += `，${personStr}`;

	isGenerating.value = true;
	uni.request({
		url: `${BASE_URL}/recipe/generateRecipe`,
		method: "POST",
		header: {
			"Content-Type": "application/json",
		},
		data: {
			FoodAndPerson: foodAndPerson,
			remark: generateForm.remark || "",
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				recipes.value = Array.isArray(data.data) ? data.data : [];
				currentIndex.value = 0;
				isGeneratedRecipe.value = true;
				closeGenerateModal();
				uni.showToast({ title: "生成成功", icon: "success" });
			} else {
				// 检查是否包含"全局异常捕获"或"解析食谱数据失败"等错误信息
				const errorMessage = data?.message || "";
				if (errorMessage.includes("全局异常捕获") || errorMessage.includes("解析食谱数据失败")) {
					validationError.value = "这个似乎不能吃呢";
				} else {
					validationError.value = errorMessage || "生成失败";
				}
			}
		},
		fail: () => {
			validationError.value = "网络异常，生成失败";
		},
		complete: () => {
			isGenerating.value = false;
		},
	});
};

// 收藏食谱
const onStarRecipe = (recipe) => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	openLoading("收藏中…");
	uni.request({
		url: `${BASE_URL}/recipe/starRecipe`,
		method: "POST",
		header: {
			"Content-Type": "application/json",
			Authorization: `Bearer ${authToken}`,
		},
		data: {
			recipeName: recipe.recipeName,
			recipeFoods: recipe.recipeFoods,
			recipePersons: recipe.recipePersons,
			recipeSteps: recipe.recipeSteps,
		},
		success: ({ data }) => {
			closeLoading();
			if (data?.code === 0) {
				uni.showToast({ title: "收藏成功", icon: "success" });
			} else {
				uni.showToast({
					title: data?.message || "收藏失败",
					icon: "none",
				});
			}
		},
		fail: () => {
			closeLoading();
			uni.showToast({ title: "网络异常，收藏失败", icon: "none" });
		},
	});
};

// 删除食谱
const onDeleteRecipe = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.showModal({
		title: "删除食谱",
		editable: true,
		placeholderText: "请输入要删除的食谱名称",
		success: (res) => {
			if (!res.confirm) return;
			const recipeName = (res.content || "").trim();
			if (!recipeName) {
				uni.showToast({ title: "食谱名称不能为空", icon: "none" });
				return;
			}
			openLoading("删除中…");
			uni.request({
				url: `${BASE_URL}/recipe/deleteRecipe`,
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				data: {
					recipeName: recipeName,
				},
				success: ({ data }) => {
					closeLoading();
					if (data?.code === 0) {
						uni.showToast({ title: "删除成功", icon: "success" });
						fetchRecipes();
					} else {
						uni.showToast({
							title: data?.message || "删除失败",
							icon: "none",
						});
					}
				},
				fail: () => {
					closeLoading();
					uni.showToast({ title: "网络异常，删除失败", icon: "none" });
				},
			});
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
	fetchRecipes();
});
onPullDownRefresh(fetchRecipes);

const formatSteps = (steps) => {
	if (!steps) return [];
	const normalized = steps.replace(/\r/g, "").trim();
	if (!normalized) return [];

	const numbered = normalized
		.split(/(?=(?:\d+\s*[\.、:：)]))/)
		.map((item) => item.trim())
		.filter(Boolean)
		.map((item) => item.replace(/^\d+\s*[\.、:：)]\s*/, "").trim());

	if (numbered.length > 1) {
		return numbered;
	}

	return normalized
		.split(/[；;。]/)
		.map((item) => item.trim())
		.filter(Boolean);
};
</script>

<style scoped>
.page {
	min-height: 100vh;
	background: #b8f0ef;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding-top: 10rpx;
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

.back-btn {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	background: #f2fbff;
	border: 4rpx solid #a7e1de;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36rpx;
	color: #4aa992;
	box-shadow: 0 6rpx 14rpx rgba(0, 0, 0, 0.12);
}

.back-btn-container {
	position: absolute;
	right: 18rpx;
	bottom: 15rpx;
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
	padding-bottom: 170rpx;
	box-sizing: border-box;
}

.content {
	width: 700rpx;
	background: #fff;
	border-radius: 32rpx;
	padding: 6rpx 26rpx 10rpx;
	box-sizing: border-box;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
}

.recipe-container {
	width: 100%;
}

.recipe-swiper {
	width: 100%;
	height: 900rpx;
}

.swiper-item {
	display: flex;
	align-items: center;
	justify-content: center;
}

.recipe-card {
	width: 100%;
	height: 100%;
	background: #f8fffb;
	border-radius: 24rpx;
	border: 2rpx solid rgba(0, 0, 0, 0.04);
	padding: 30rpx;
	box-sizing: border-box;
	display: flex;
	flex-direction: column;
	gap: 20rpx;
	position: relative;
}

.recipe-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding-bottom: 20rpx;
	border-bottom: 2rpx solid rgba(122, 198, 94, 0.2);
}

.recipe-name {
	font-size: 36rpx;
	font-weight: 600;
	color: #2f4040;
}

.star-btn {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background: #fff;
	border-radius: 50%;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.star-icon {
	font-size: 32rpx;
}

.recipe-section {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.section-label {
	font-size: 28rpx;
	font-weight: 600;
	color: #4aa992;
}

.section-content {
	font-size: 26rpx;
	color: #2f4040;
	line-height: 1.6;
}

.steps-section {
	flex: 1;
}

.steps-content {
	white-space: pre-wrap;
	word-break: break-all;
}

.steps-list {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}

.step-item {
	display: flex;
	align-items: flex-start;
	gap: 12rpx;
}

.step-index {
	font-size: 26rpx;
	color: #4aa992;
	font-weight: 600;
	line-height: 1.6;
}

.step-content {
	flex: 1;
	font-size: 26rpx;
	color: #2f4040;
	line-height: 1.6;
}

.page-indicator {
	margin-top: 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 20rpx;
}

.page-text {
	font-size: 24rpx;
	color: #8fa29b;
}

.empty {
	text-align: center;
	color: #8fa29b;
	padding: 40rpx 0 20rpx;
}

.error {
	margin-top: 20rpx;
	color: #f44336;
	text-align: center;
	font-size: 26rpx;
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

.action-icon-generate {
	font-size: 36rpx;
}

.action-icon-delete {
	color: #f26a4f;
}

.action-text {
	font-size: 26rpx;
	color: #455d57;
}

.action-wrapper {
	width: 620rpx;
	background: #fff;
	border-radius: 32rpx;
	padding: 24rpx 36rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
	margin-top: auto;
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
	padding: 30rpx;
	border-bottom: 2rpx solid rgba(0, 0, 0, 0.05);
}

.modal-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.modal-close {
	font-size: 36rpx;
	color: #999;
	width: 50rpx;
	height: 50rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.modal-body {
	flex: 1;
	padding: 30rpx;
	max-height: 60vh;
}

.validation-error {
	background: #fff3f3;
	border: 2rpx solid #ff6b6b;
	border-radius: 16rpx;
	padding: 16rpx 24rpx;
	margin-bottom: 24rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	width: 80%;
	box-sizing: border-box;
}

.error-text {
	font-size: 26rpx;
	color: #ff6b6b;
	font-weight: 500;
	text-align: center;
	word-break: break-word;
	line-height: 1.5;
}

.modal-section {
	margin-bottom: 30rpx;
}

.modal-label {
	font-size: 28rpx;
	font-weight: 600;
	color: #4aa992;
	display: block;
	margin-bottom: 16rpx;
}

.modal-input {
	width: 100%;
	padding: 20rpx;
	background: #f8fffb;
	border-radius: 16rpx;
	border: 2rpx solid rgba(0, 0, 0, 0.04);
	font-size: 26rpx;
	color: #2f4040;
	box-sizing: border-box;
}

.food-grid {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
	align-items: flex-start;
}

.food-item {
	padding: 16rpx 22rpx;
	background: #e0e0e0;
	border-radius: 16rpx;
	transition: all 0.3s;
	display: inline-flex;
	align-items: center;
	justify-content: flex-start;
	flex: none;
	max-width: 100%;
	box-sizing: border-box;
	white-space: normal;
	word-break: break-word;
	text-align: left;
}

.food-item.selected {
	background: #4aa992;
}

.food-text {
	font-size: 26rpx;
	color: #2f4040;
	line-height: 1.5;
	word-break: break-word;
	white-space: normal;
}

.food-item.selected .food-text {
	color: #fff;
}

.person-list {
	display: flex;
	flex-wrap: wrap;
	gap: 12rpx;
}

.person-item {
	padding: 20rpx;
	background: #e0e0e0;
	border-radius: 16rpx;
	transition: all 0.3s;
	display: inline-flex;
	align-items: center;
	flex: 0 1 auto;
	width: auto;
	max-width: 100%;
	align-self: flex-start;
	box-sizing: border-box;
	word-break: break-word;
	white-space: normal;
	text-align: left;
}

.person-item.selected {
	background: #4aa992;
}

.person-text {
	font-size: 26rpx;
	color: #2f4040;
	line-height: 1.5;
	word-break: break-word;
	white-space: normal;
	text-align: left;
}

.person-item.selected .person-text {
	color: #fff;
}

.modal-footer {
	display: flex;
	gap: 20rpx;
	padding: 30rpx;
	border-top: 2rpx solid rgba(0, 0, 0, 0.05);
}

.modal-btn {
	flex: 1;
	padding: 20rpx 0;
	text-align: center;
	border-radius: 16rpx;
	font-size: 28rpx;
}

.cancel-btn {
	background: #f5f5f5;
	color: #666;
}

.confirm-btn {
	background: #4aa992;
	color: #fff;
}

.loading-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.35);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 2000;
}

.loading-box {
	width: 220rpx;
	height: 220rpx;
	background: #fff;
	border-radius: 24rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 24rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.1);
}

.loading-spinner {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	border: 8rpx solid #e0f4f1;
	border-top-color: #4aa992;
	animation: spinner 1s linear infinite;
}

.loading-text {
	font-size: 28rpx;
	color: #333;
}

@keyframes spinner {
	0% {
		transform: rotate(0deg);
	}
	100% {
		transform: rotate(360deg);
	}
}
</style>
