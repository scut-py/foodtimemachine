<template>
	<view class="page">
		<view v-if="safeAreaTop" :style="{ height: safeAreaTop + 'px' }"></view>
		<view class="header">
			<text class="title">个人中心</text>
		</view>

		<view class="body">
			<view class="profile-card">
				<view class="profile-row">
					<text class="profile-label">用户名</text>
					<text class="profile-value">{{
						userInfo.fridgeName || "未知"
					}}</text>
				</view>
				<view class="profile-row">
					<text class="profile-label">邮箱</text>
					<text class="profile-value">{{ userInfo.fridgeEmail || "-" }}</text>
				</view>
			</view>

			<view class="action-grid">
				<view class="action-card" @tap="openChangePwd">
					<view class="action-icon">🔐</view>
					<text class="action-text">修改密码</text>
				</view>
				<view class="action-card" @tap="openChangeName">
					<view class="action-icon">✏️</view>
					<text class="action-text">修改冰箱名</text>
				</view>
				<view class="action-card" @tap="onLogout">
					<view class="action-icon">🚪</view>
					<text class="action-text">登出系统</text>
				</view>
				<view class="action-card danger" @tap="openCancelAccount">
					<view class="action-icon">⚠️</view>
					<text class="action-text">注销账号</text>
				</view>
			</view>
		</view>

		<!-- 修改密码 -->
		<view v-if="showPwdModal" class="modal-overlay" @tap="closeChangePwd">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">修改密码</text>
					<text class="modal-close" @tap="closeChangePwd">✕</text>
				</view>
				<view class="modal-body">
					<view class="modal-section">
						<text class="modal-label">邮箱</text>
						<input
							v-model="changePwdForm.email"
							
							placeholder="请输入邮箱"
						/>
					</view>
					<view class="modal-section">
						<text class="modal-label">原密码</text>
						<input
							v-model="changePwdForm.oldPwd"
							
							type="password"
							placeholder="请输入原密码"
						/>
					</view>
					<view class="modal-section">
						<text class="modal-label">新密码</text>
						<input
							v-model="changePwdForm.newPwd"
							
							type="password"
							placeholder="请输入新密码"
						/>
					</view>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel-btn" @tap="closeChangePwd">取消</view>
					<view class="modal-btn confirm-btn" @tap="submitChangePwd">确认修改</view>
				</view>
			</view>
		</view>

		<!-- 修改冰箱名 -->
		<view v-if="showNameModal" class="modal-overlay" @tap="closeChangeName">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">修改冰箱名</text>
					<text class="modal-close" @tap="closeChangeName">✕</text>
				</view>
				<view class="modal-body">
					<view class="modal-section">
						<text class="modal-label">新冰箱名</text>
						<input
							v-model="changeNameForm.name"
							
							placeholder="请输入新的用户名"
						/>
					</view>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel-btn" @tap="closeChangeName">取消</view>
					<view class="modal-btn confirm-btn" @tap="submitChangeName">确认修改</view>
				</view>
			</view>
		</view>

		<!-- 注销账号 -->
		<view
			v-if="showCancelModal"
			class="modal-overlay"
			@tap="closeCancelAccount"
		>
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">注销账号</text>
					<text class="modal-close" @tap="closeCancelAccount">✕</text>
				</view>
				<view class="modal-body">
					<view class="modal-section">
						<text class="modal-label">邮箱</text>
						<input
							v-model="cancelForm.email"
							
							placeholder="请输入邮箱"
						/>
					</view>
					<view class="modal-section">
						<text class="modal-label">密码</text>
						<input
							v-model="cancelForm.password"
							
							type="password"
							placeholder="请输入密码"
						/>
					</view>
					<view class="modal-section">
						<text class="modal-label">验证码</text>
						<view class="code-row">
							<input
								v-model="cancelForm.code"
								
								placeholder="请输入验证码"
							/>
							<view class="code-btn" @tap="sendCancelCode">
								{{ cancelCountdown > 0 ? `${cancelCountdown}s` : "发送验证码" }}
							</view>
						</view>
					</view>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel-btn" @tap="closeCancelAccount">取消</view>
					<view class="modal-btn confirm-btn danger" @tap="submitCancelAccount"
						>确认注销</view
					>
				</view>
			</view>
		</view>

		<view v-if="alertState.visible" class="alert-overlay">
			<view class="alert-box">
				<text class="alert-title">提示</text>
				<text class="alert-message">{{ alertState.message }}</text>
				<view class="alert-btn" @tap="closeAlert">确定</view>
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
			<view class="tab-item" @tap="navigateTo('/pages/recipe/index')">
				<image class="tab-icon" src="/static/recipe_gray.png" mode="aspectFit" />
				<text class="tab-text">食谱</text>
			</view>
			<view class="tab-item active" @tap="navigateTo('/pages/home/index')">
				<image class="tab-icon" src="/static/home_green.png" mode="aspectFit" />
				<text class="tab-text">我的</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from "vue";
import { getValidToken, clearAuthToken } from "../utils/auth.js";

const userInfo = reactive({
	fridgeName: "",
	fridgeEmail: "",
});
const safeAreaTop = ref(0);
const SAFE_AREA_EXTRA = 28;
const showPwdModal = ref(false);
const showNameModal = ref(false);
const showCancelModal = ref(false);

const changePwdForm = reactive({
	email: "",
	oldPwd: "",
	newPwd: "",
});

const changeNameForm = reactive({
	name: "",
});

const cancelForm = reactive({
	email: "",
	password: "",
	code: "",
});
const cancelCountdown = ref(0);
let cancelTimer = null;
const alertState = reactive({
	visible: false,
	message: "",
});

const BASE_URL =
	import.meta.env?.VITE_BASE_URL ||
	uni.getStorageSync("BASE_URL") ||
	"http://42.194.243.129:8080";

const ensureAuthToken = () => {
	const authToken = getValidToken();
	if (!authToken) {
		showAlert("未登录或登录已过期，请重新登录");
	}
	return authToken;
};

const showAlert = (message) => {
	alertState.message = message;
	alertState.visible = true;
};

const closeAlert = () => {
	alertState.visible = false;
	alertState.message = "";
};

const fetchUserInfo = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.request({
		url: `${BASE_URL}/fridge/getCurrent`,
		method: "GET",
		header: {
			Authorization: `Bearer ${authToken}`,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				userInfo.fridgeName = data.data?.fridgeName || "";
				userInfo.fridgeEmail = data.data?.fridgeEmail || "";
			} else {
				showAlert(data?.message || "获取用户信息失败");
			}
		},
		fail: () => {
			showAlert("网络异常，无法获取用户信息");
		},
	});
};

const openChangePwd = () => {
	changePwdForm.email = userInfo.fridgeEmail || "";
	changePwdForm.oldPwd = "";
	changePwdForm.newPwd = "";
	showPwdModal.value = true;
};
const closeChangePwd = () => {
	showPwdModal.value = false;
};

const submitChangePwd = () => {
	if (!changePwdForm.email || !changePwdForm.oldPwd || !changePwdForm.newPwd) {
		if (!changePwdForm.email) {
			showAlert("请您输入邮箱");
		} else if (!changePwdForm.oldPwd) {
			showAlert("请您输入密码");
		} else {
			showAlert("请您输入新密码");
		}
		return;
	}
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.request({
		url: `${BASE_URL}/fridge/changePwd`,
		method: "POST",
		header: {
			"Content-Type": "application/json",
			Authorization: `Bearer ${authToken}`,
		},
		data: {
			fridgeEmail: changePwdForm.email,
			fridgePassword: changePwdForm.oldPwd,
			fridgeNewPassword: changePwdForm.newPwd,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				uni.showToast({ title: "修改成功", icon: "success" });
				closeChangePwd();
			} else {
				showAlert(data?.message || "修改失败，密码错误或其他原因");
			}
		},
		fail: () => {
			showAlert("网络异常，修改失败");
		},
	});
};

const openChangeName = () => {
	changeNameForm.name = userInfo.fridgeName || "";
	showNameModal.value = true;
};
const closeChangeName = () => {
	showNameModal.value = false;
};

const submitChangeName = () => {
	if (!changeNameForm.name) {
		showAlert("请您输入新的用户名");
		return;
	}
	const authToken = ensureAuthToken();
	if (!authToken) return;

	uni.request({
		url: `${BASE_URL}/fridge/changeName`,
		method: "PUT",
		header: {
			"Content-Type": "application/json",
			Authorization: `Bearer ${authToken}`,
		},
		data: {
			fridgeName: changeNameForm.name,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				uni.showToast({ title: "修改成功", icon: "success" });
				userInfo.fridgeName = changeNameForm.name;
				closeChangeName();
			} else {
				showAlert(data?.message || "修改失败");
			}
		},
		fail: () => {
			showAlert("网络异常，修改失败");
		},
	});
};

const onLogout = () => {
	const authToken = ensureAuthToken();
	if (!authToken) return;
	uni.showModal({
		title: "确认登出",
		content: "确定要登出系统吗？",
		success: (res) => {
			if (!res.confirm) return;
			uni.request({
				url: `${BASE_URL}/fridge/logout`,
				method: "POST",
				header: {
					Authorization: `Bearer ${authToken}`,
				},
				success: ({ data }) => {
					if (data?.code === 0) {
						uni.showToast({ title: "已登出", icon: "success" });
						clearAuthToken();
						
						setTimeout(() => {
							uni.reLaunch({
								url: '/pages/login/index'
							});
						}, 1000);
						
					} else {
						uni.showToast({
							title: data?.message || "登出失败",
							icon: "none",
						});
					}
				},
				fail: () => {
					uni.showToast({ title: "网络异常，登出失败", icon: "none" });
				},
			});
		},
	});
};

const openCancelAccount = () => {
	cancelForm.email = userInfo.fridgeEmail || "";
	cancelForm.password = "";
	cancelForm.code = "";
	showCancelModal.value = true;
};
const closeCancelAccount = () => {
	showCancelModal.value = false;
};

const sendCancelCode = async () => {
	if (cancelCountdown.value > 0) return;
	if (!cancelForm.email) {
		showAlert("请您输入邮箱");
		return;
	}
	try {
		const response = await uni.request({
			url: `${BASE_URL}/fridge/sendCode?fridgeEmail=${encodeURIComponent(
				cancelForm.email
			)}`,
			method: "POST",
			header: {
				"Content-Type": "application/x-www-form-urlencoded",
			},
		});

		if (response.statusCode === 200) {
			uni.showToast({ title: "验证码已发送", icon: "success" });
			startCancelCountdown();
		} else {
			showAlert("验证码发送失败，请稍后重试");
		}
	} catch (error) {
		showAlert("网络异常，发送失败");
	}
};

const startCancelCountdown = () => {
	cancelCountdown.value = 60;
	if (cancelTimer) {
		clearInterval(cancelTimer);
	}
	cancelTimer = setInterval(() => {
		if (cancelCountdown.value > 0) {
			cancelCountdown.value -= 1;
		} else {
			clearInterval(cancelTimer);
			cancelTimer = null;
		}
	}, 1000);
};

const submitCancelAccount = () => {
	if (!cancelForm.email || !cancelForm.password || !cancelForm.code) {
		if (!cancelForm.email) {
			showAlert("请您输入邮箱");
		} else if (!cancelForm.password) {
			showAlert("请您输入密码");
		} else {
			showAlert("请您输入验证码");
		}
		return;
	}
	const authToken = ensureAuthToken();
	if (!authToken) return;
	uni.request({
		url: `${BASE_URL}/fridge/cancelAccount`,
		method: "POST",
		header: {
			"Content-Type": "application/json",
			Authorization: `Bearer ${authToken}`,
		},
		data: {
			fridgeEmail: cancelForm.email,
			fridgePassword: cancelForm.password,
			verificationCode: cancelForm.code,
		},
		success: ({ data }) => {
			if (data?.code === 0) {
				uni.showToast({ title: "账号已注销", icon: "success" });
				closeCancelAccount();
				clearAuthToken();
				setTimeout(() => {
					uni.reLaunch({
						url: '/pages/login/index'
					});
				}, 1000);
			} else {
				showAlert(data?.message || "注销失败，密码或验证码错误");
			}
		},
		fail: () => {
			showAlert("网络异常，注销失败");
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
	fetchUserInfo();
});

onUnmounted(() => {
	if (cancelTimer) {
		clearInterval(cancelTimer);
		cancelTimer = null;
	}
});
</script>

<style scoped>
.page {
	min-height: 100vh;
	background: #b8f0ef;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 10rpx 0 150rpx;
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
	width: 680rpx;
	display: flex;
	flex-direction: column;
	gap: 30rpx;
}

.profile-card {
	background: #fff;
	border-radius: 32rpx;
	padding: 36rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.08);
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.profile-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.profile-label {
	font-size: 28rpx;
	color: #4aa992;
	font-weight: 600;
}

.profile-value {
	font-size: 30rpx;
	color: #2f4040;
}

.action-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 24rpx;
}

.action-card {
	background: #f2fbff;
	border-radius: 28rpx;
	padding: 36rpx 0;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
	box-shadow: 0 10rpx 20rpx rgba(0, 0, 0, 0.05);
}

.action-card.danger {
	background: #ffeaea;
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

.action-card.danger .action-icon {
	border-color: #f7b3b3;
	color: #f26a4f;
}

.action-text {
	font-size: 28rpx;
	color: #455d57;
}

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
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.modal-body {
	padding: 30rpx;
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.modal-section {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}

.modal-label {
	font-size: 28rpx;
	color: #4aa992;
	font-weight: 600;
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

.code-row {
	display: flex;
	gap: 16rpx;
}

.code-btn {
	width: 200rpx;
	background: #4aa992;
	border-radius: 16rpx;
	color: #fff;
	font-size: 26rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.modal-footer {
	display: flex;
	gap: 20rpx;
	padding: 24rpx 30rpx 30rpx;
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

.confirm-btn.danger {
	background: #f26a4f;
}

.alert-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.45);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 2200;
}

.alert-box {
	width: 520rpx;
	background: #fff;
	border-radius: 28rpx;
	padding: 40rpx 30rpx 30rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 30rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.12);
}

.alert-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.alert-message {
	font-size: 28rpx;
	color: #555;
	text-align: center;
	line-height: 1.5;
}

.alert-btn {
	width: 200rpx;
	padding: 16rpx 0;
	background: #4aa992;
	color: #fff;
	border-radius: 16rpx;
	text-align: center;
	font-size: 28rpx;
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