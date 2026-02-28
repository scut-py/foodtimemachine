<template>
	<view class="page">
		<view v-if="safeAreaTop" :style="{ height: safeAreaTop + 'px' }"></view>
		<view class="header">
			<text class="title">家庭成员</text>
		</view>

		<view class="body">
			<view class="content">
				<view class="table-card">
					<view class="table-row table-head">
						<text class="table-cell col-name">姓名</text>
						<text class="table-cell col-age">年龄</text>
						<text class="table-cell col-limit">忌口</text>
					</view>

					<scroll-view
						v-if="persons.length"
						scroll-y
						class="table-body"
					>
						<view
							class="table-row"
							v-for="(item, index) in persons"
							:key="`${item.personName || 'unknown'}-${index}`"
						>
							<text class="table-cell col-name" :title="item.personName">
								{{ item.personName || "-" }}
							</text>
							<text class="table-cell col-age">
								{{ item.personAge ?? "-" }}
							</text>
							<text
								class="table-cell col-limit"
								:title="item.personFoodCantEat"
							>
								{{ item.personFoodCantEat || "无" }}
							</text>
						</view>
					</scroll-view>

					<view v-else-if="!loading" class="empty">
						暂无家庭成员，请添加
					</view>
				</view>

				<view v-if="errorMsg" class="error">
					{{ errorMsg }}
				</view>
			</view>

			<view class="action-wrapper">
				<view class="action-panel">
					<view class="action-btn" @tap="onAddPerson">
						<view class="action-icon action-icon-add">+</view>
						<text class="action-text">添加</text>
					</view>
					<view class="action-btn" @tap="onEditPerson">
						<view class="action-icon action-icon-edit">✎</view>
						<text class="action-text">修改</text>
					</view>
					<view class="action-btn" @tap="onDeletePerson">
						<view class="action-icon action-icon-delete">-</view>
						<text class="action-text">删除</text>
					</view>
				</view>
			</view>
		</view>

		<view class="tabbar">
			<view class="tab-item" @tap="navigateTo('/pages/food/index')">
				<image class="tab-icon" src="/static/food_gray.png" mode="aspectFit" />
				<text class="tab-text">食物</text>
			</view>
			<view class="tab-item active" @tap="navigateTo('/pages/person/index')">
				<image class="tab-icon" src="/static/person_green.png" mode="aspectFit" />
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
	</view>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { onPullDownRefresh } from "@dcloudio/uni-app";
import { getValidToken } from "../utils/auth.js";

const persons = ref([]);
const loading = ref(false);
const errorMsg = ref("");
const safeAreaTop = ref(0);
const SAFE_AREA_EXTRA = 28;
let loadingVisible = false;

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

const fetchPersons = () => {
	if (!BASE_URL) {
		errorMsg.value = "未设置接口地址";
		return;
	}
	const authToken = ensureAuthToken();
	if (!authToken) return;

	loading.value = true;
	errorMsg.value = "";
	uni.request({
		url: `${BASE_URL}/person/getAll`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				persons.value = Array.isArray(data.data) ? data.data : [];
			} else {
				errorMsg.value = data?.message || "获取成员失败";
			}
		},
		fail: () => {
			errorMsg.value = "网络异常，无法获取成员信息";
		},
		complete: () => {
			loading.value = false;
			uni.stopPullDownRefresh();
		},
	});
};

const parsePersonInput = (content) => {
	const parts = content
		.split(/[,，]/)
		.map((item) => item.trim())
		.filter((item) => item !== "");
	if (parts.length < 1) {
		return null;
	}
	const [personName, ageStr, cantEat] = parts;
	const result = {
		personName,
		personAge: ageStr ? Number(ageStr) : undefined,
		personFoodCantEat: cantEat || "",
	};
	if (!result.personName) {
		return null;
	}
	if (ageStr && Number.isNaN(result.personAge)) {
		return "年龄需为数字";
	}
	if (ageStr && (result.personAge < 0 || result.personAge > 122 || !Number.isInteger(result.personAge))) {
		return "人员年龄不合理";
	}
	return result;
};

const promptPersonInput = (title, placeholder, onConfirm) => {
	uni.showModal({
		title,
		editable: true,
		placeholderText: placeholder,
		success: (res) => {
			if (!res.confirm) return;
			const parsed = parsePersonInput(res.content || "");
			if (!parsed) {
				uni.showToast({ title: "输入格式不正确", icon: "none" });
				return;
			}
			if (typeof parsed === "string") {
				uni.showToast({ title: parsed, icon: "none" });
				return;
			}
			onConfirm(parsed);
		},
	});
};

const onAddPerson = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	promptPersonInput(
		"添加成员",
		"示例：张三,25,香菜",
		({ personName, personAge, personFoodCantEat }) => {
			openLoading("添加中…");
			uni.request({
				url: `${BASE_URL}/person/addPerson`,
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				data: {
					personName,
					personAge: personAge ?? 0,
					personFoodCantEat,
				},
				success: ({ data }) => {
					closeLoading();
					if (data?.code === 0) {
						uni.showToast({ title: "添加成功", icon: "success" });
						fetchPersons();
					} else {
						uni.showToast({
							title: data?.message || "添加失败",
							icon: "none",
						});
					}
				},
				fail: () => {
					closeLoading();
					uni.showToast({ title: "网络异常，添加失败", icon: "none" });
				},
			});
		}
	);
};

const onEditPerson = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	promptPersonInput(
		"修改成员",
		"示例：张三,30,葱花",
		({ personName, personAge, personFoodCantEat }) => {
			openLoading("修改中…");
			uni.request({
				url: `${BASE_URL}/person/changePersonInfo`,
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				data: {
					personName,
					personAge: personAge ?? 0,
					personFoodCantEat,
				},
				success: ({ data }) => {
					closeLoading();
					if (data?.code === 0) {
						uni.showToast({ title: "修改成功", icon: "success" });
						fetchPersons();
					} else {
						uni.showToast({
							title: data?.message || "修改失败",
							icon: "none",
						});
					}
				},
				fail: () => {
					closeLoading();
					uni.showToast({ title: "网络异常，修改失败", icon: "none" });
				},
			});
		}
	);
};

const onDeletePerson = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;
	uni.showModal({
		title: "删除成员",
		editable: true,
		placeholderText: "请输入要删除的姓名",
		success: (res) => {
			if (!res.confirm) return;
			const personName = (res.content || "").trim();
			if (!personName) {
				uni.showToast({ title: "姓名不能为空", icon: "none" });
			 return;
			}
			openLoading("删除中…");
			uni.request({
				url: `${BASE_URL}/person/deletePerson`,
				method: "POST",
				header: {
					"Content-Type": "application/json",
					Authorization: `Bearer ${authToken}`,
				},
				data: {
					personName: personName,
				},
				success: ({ data }) => {
					closeLoading();
					if (data?.code === 0) {
						uni.showToast({ title: "删除成功", icon: "success" });
						fetchPersons();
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
	fetchPersons();
});
onPullDownRefresh(fetchPersons);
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
	width: 650rpx;
	background: #fff;
	border-radius: 32rpx;
	padding: 6rpx 26rpx 10rpx;
	box-sizing: border-box;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
}

.table-card {
	background: #f8fffb;
	border-radius: 24rpx;
	border: 2rpx solid rgba(0, 0, 0, 0.04);
	padding: 20rpx;
	box-sizing: border-box;
}

.table-head {
	background: rgba(122, 198, 94, 0.15);
	border-radius: 16rpx;
	padding: 16rpx 12rpx;
	font-weight: 600;
}

.table-body {
	max-height: 500rpx;
	margin-top: 12rpx;
}

.table-row {
	display: grid;
	grid-template-columns: 0.9fr 2fr 2fr;
	column-gap: 12rpx;
	align-items: center;
	padding: 12rpx;
	border-bottom: 1rpx solid rgba(0, 0, 0, 0.05);
}

.table-row:last-child {
	border-bottom: none;
}

.table-cell {
	font-size: 26rpx;
	color: #2f4040;
}

.col-age {
	text-align: center;
}

.col-limit {
	text-align: left;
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

.action-icon-edit {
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
</style>