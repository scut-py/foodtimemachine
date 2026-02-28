<template>
	<view class="flex-col">
	  <view class="flex-col self-stretch group">
	    <view class="flex-col items-center self-stretch section">
	      <image
	        class="image"
	        src="../../static/1.png"
	      />
	      <text class="text mt-29">美味即刻生成!</text>
	    </view>
	    <view class="flex-col self-stretch relative section_2">
	      <view class="flex-col items-start group_2">
	        <text class="font text_2">邮箱</text>
	        <!-- <text class="font_2 text_3 mt-21">请输入邮箱</text> -->
	      <input class="font_2 text_3 mt-21" v-model="formData.fridgeEmail" placeholder="请输入邮箱" type="text" />
		  </view>
	      <view class="flex-col items-start group_3">
	        <text class="font text_4">密码</text>
	        
			<input class="font_2 mt-19" v-model="formData.fridgeNewPassword" placeholder="请输入新密码" type="password" />
	      </view>
	      <view class="flex-row justify-between group_4">
	        <view class="flex-col items-start self-center">
	          <text class="font text_5">验证码</text>
	          
			  <input class="mt-16 font_2" v-model="formData.verificationCode" placeholder="请输入验证码" type="text" />
	        </view>
	        
			
			<view class="flex-col justify-start items-center self-start text-wrapper" @click="sendVerificationCode">
				          <text class="text_6">{{ countdown > 0 ? `${countdown}s` : '发送' }}</text>
				        </view>
			
			
			
			
	      </view>
	    </view>
	    
		
		<view class="flex-col justify-start items-center self-center relative text-wrapper_2" @click="forgetPassword">
			      <text class="text_7">提交</text>
			    </view>
		
	  </view>
	  <view class="flex-row self-center mt-25">
	    <text class="shrink-0 font_3 text_8">修改密码成功?</text>
	    <text class="font_3 text_9 ml-7" @click="goToLogin">现在登录</text>
	  </view>
	</view>
</template>

<script>
	export default {
	  data() {
	    return {
	      formData: {
	        fridgeEmail: '',
	        fridgeNewPassword: '',
	        verificationCode: ''
	      },
	      confirmPassword: '',
	      countdown: 0,
	      timer: null,
	      baseUrl: 'http://42.194.243.129:8080' // 请替换为实际的后端API地址
	    }
	  },
	  methods: {
	    // 发送验证码
	    async sendVerificationCode() {
	      if (this.countdown > 0) return;
	      
	      if (!this.formData.fridgeEmail) {
	        uni.showToast({
	          title: '请输入邮箱',
	          icon: 'none'
	        });
	        return;
	      }
	      
	      // 验证邮箱格式
	      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
	      if (!emailRegex.test(this.formData.fridgeEmail)) {
	        uni.showToast({
	          title: '请输入正确的邮箱格式',
	          icon: 'none'
	        });
	        return;
	      }
	      
	      try {
	        const response = await uni.request({
	          url: `${this.baseUrl}/fridge/sendCode?fridgeEmail=${encodeURIComponent(this.formData.fridgeEmail)}`,
	          method: 'POST',
	          header: {
	            'Content-Type': 'application/x-www-form-urlencoded'
	          }
	        });
	        
	        if (response.statusCode === 200) {
	        	uni.showToast({
	        		title: '验证码发送成功',
	        		icon: 'success'
	        	});
	        	this.startCountdown();
	        } else {
	        	uni.showToast({
	        		title: '验证码发送失败',
	        		icon: 'none'
	        	});
	        }
	      } catch (error) {
	        console.error('发送验证码错误:', error);
	        uni.showToast({
	          title: '网络错误，请重试',
	          icon: 'none'
	        });
	      }
	    },
	    
	    // 开始倒计时
	    startCountdown() {
	      this.countdown = 60;
	      this.timer = setInterval(() => {
	        if (this.countdown > 0) {
	          this.countdown--;
	        } else {
	          clearInterval(this.timer);
	        }
	      }, 1000);
	    },
	    
	    // 忘记密码
	    async forgetPassword() {
	      if (!this.formData.fridgeEmail || !this.formData.fridgeNewPassword || 
	          !this.formData.verificationCode) {
	        uni.showToast({
	          title: '请填写完整信息',
	          icon: 'none'
	        });
	        return;
	      }
	      
	      // 验证邮箱格式
	      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
	      if (!emailRegex.test(this.formData.fridgeEmail)) {
	        uni.showToast({
	          title: '请输入正确的邮箱格式',
	          icon: 'none'
	        });
	        return;
	      }
	      
	      
	      
	      // 验证密码长度（根据需求调整）
	      if (this.formData.fridgeNewPassword.length < 6) {
	        uni.showToast({
	          title: '密码长度至少6位',
	          icon: 'none'
	        });
	        return;
	      }
	      
	      try {
	        const response = await uni.request({
	          url: `${this.baseUrl}/fridge/forgetPwd`,
	          method: 'POST',
	          data: {
	            fridgeEmail: this.formData.fridgeEmail,
	            fridgeNewPassword: this.formData.fridgeNewPassword,
	            verificationCode: this.formData.verificationCode
	          },
	          header: {
	            'Content-Type': 'application/json'
	          }
	        });
	        
	        if (response.statusCode === 200) {
	          uni.showToast({
	            title: '密码重置成功',
	            icon: 'success'
	          });
	          
			  setTimeout(() => {
			  	uni.reLaunch({
			  		url: '/pages/login/index'
			  	});
			  }, 1000);
	        } else {
	          uni.showToast({
	            title: response[1].data.message || '密码重置失败',
	            icon: 'none'
	          });
	        }
	      } catch (error) {
	        console.error('忘记密码错误:', error);
	        uni.showToast({
	          title: '网络错误，请重试',
	          icon: 'none'
	        });
	      }
	    },
	    
	    // 跳转到登录页面
	    goToLogin() {
	      uni.redirectTo({
	        url: '/pages/login/index'
	      });
	    }
	  },
	  
	  beforeUnmount() {
	    if (this.timer) {
	      clearInterval(this.timer);
	    }
	  }
	}
</script>

<style>
	/************************************************************
	** 请将全局样式拷贝到项目的全局 CSS 文件或者当前页面的顶部 **
	** 否则页面将无法正常显示                                  **
	************************************************************/
	
	html {
	  font-size: 16px;
	}
	
	body {
	  margin: 0;
	  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen', 'Ubuntu', 'Cantarell', 'Fira Sans',
	    'Droid Sans', 'Helvetica Neue', 'Microsoft Yahei', sans-serif;
	  -webkit-font-smoothing: antialiased;
	  -moz-osx-font-smoothing: grayscale;
	}
	
	view,
	image,
	text {
	  box-sizing: border-box;
	  flex-shrink: 0;
	}
	
	#app {
	  width: 100vw;
	  height: 100vh;
	}
	
	.flex-row {
	  display: flex;
	  flex-direction: row;
	}
	
	.flex-col {
	  display: flex;
	  flex-direction: column;
	}
	
	.justify-start {
	  justify-content: flex-start;
	}
	
	.justify-end {
	  justify-content: flex-end;
	}
	
	.justify-center {
	  justify-content: center;
	}
	
	.justify-between {
	  justify-content: space-between;
	}
	
	.justify-around {
	  justify-content: space-around;
	}
	
	.justify-evenly {
	  justify-content: space-evenly;
	}
	
	.items-start {
	  align-items: flex-start;
	}
	
	.items-end {
	  align-items: flex-end;
	}
	
	.items-center {
	  align-items: center;
	}
	
	.items-baseline {
	  align-items: baseline;
	}
	
	.items-stretch {
	  align-items: stretch;
	}
	
	.self-start {
	  align-self: flex-start;
	}
	
	.self-end {
	  align-self: flex-end;
	}
	
	.self-center {
	  align-self: center;
	}
	
	.self-baseline {
	  align-self: baseline;
	}
	
	.self-stretch {
	  align-self: stretch;
	}
	
	.flex-1 {
	  flex: 1 1 0%;
	}
	
	.flex-auto {
	  flex: 1 1 auto;
	}
	
	.grow {
	  flex-grow: 1;
	}
	
	.grow-0 {
	  flex-grow: 0;
	}
	
	.shrink {
	  flex-shrink: 1;
	}
	
	.shrink-0 {
	  flex-shrink: 0;
	}
	
	.relative {
	  position: relative;
	}
	
	.ml-2 {
	  margin-left: 3.99rpx;
	}
	
	.mt-2 {
	  margin-top: 3.99rpx;
	}
	
	.ml-4 {
	  margin-left: 7.98rpx;
	}
	
	.mt-4 {
	  margin-top: 7.98rpx;
	}
	
	.ml-6 {
	  margin-left: 11.97rpx;
	}
	
	.mt-6 {
	  margin-top: 11.97rpx;
	}
	
	.ml-8 {
	  margin-left: 15.96rpx;
	}
	
	.mt-8 {
	  margin-top: 15.96rpx;
	}
	
	.ml-10 {
	  margin-left: 19.95rpx;
	}
	
	.mt-10 {
	  margin-top: 19.95rpx;
	}
	
	.ml-12 {
	  margin-left: 23.94rpx;
	}
	
	.mt-12 {
	  margin-top: 23.94rpx;
	}
	
	.ml-14 {
	  margin-left: 27.93rpx;
	}
	
	.mt-14 {
	  margin-top: 27.93rpx;
	}
	
	.ml-16 {
	  margin-left: 31.91rpx;
	}
	
	.mt-16 {
	  margin-top: 30rpx;
	}
	
	.ml-18 {
	  margin-left: 35.9rpx;
	}
	
	.mt-18 {
	  margin-top: 35.9rpx;
	}
	
	.ml-20 {
	  margin-left: 39.89rpx;
	}
	
	.mt-20 {
	  margin-top: 39.89rpx;
	}
	
	.ml-22 {
	  margin-left: 43.88rpx;
	}
	
	.mt-22 {
	  margin-top: 43.88rpx;
	}
	
	.ml-24 {
	  margin-left: 47.87rpx;
	}
	
	.mt-24 {
	  margin-top: 47.87rpx;
	}
	
	.ml-26 {
	  margin-left: 51.86rpx;
	}
	
	.mt-26 {
	  margin-top: 51.86rpx;
	}
	
	.ml-28 {
	  margin-left: 55.85rpx;
	}
	
	.mt-28 {
	  margin-top: 55.85rpx;
	}
	
	.ml-30 {
	  margin-left: 59.84rpx;
	}
	
	.mt-30 {
	  margin-top: 59.84rpx;
	}
	
	.ml-32 {
	  margin-left: 63.83rpx;
	}
	
	.mt-32 {
	  margin-top: 63.83rpx;
	}
	
	.ml-34 {
	  margin-left: 67.82rpx;
	}
	
	.mt-34 {
	  margin-top: 67.82rpx;
	}
	
	.ml-36 {
	  margin-left: 71.81rpx;
	}
	
	.mt-36 {
	  margin-top: 71.81rpx;
	}
	
	.ml-38 {
	  margin-left: 75.8rpx;
	}
	
	.mt-38 {
	  margin-top: 75.8rpx;
	}
	
	.ml-40 {
	  margin-left: 79.79rpx;
	}
	
	.mt-40 {
	  margin-top: 79.79rpx;
	}
	
	.ml-42 {
	  margin-left: 83.78rpx;
	}
	
	.mt-42 {
	  margin-top: 83.78rpx;
	}
	
	.ml-44 {
	  margin-left: 87.77rpx;
	}
	
	.mt-44 {
	  margin-top: 87.77rpx;
	}
	
	.ml-46 {
	  margin-left: 91.76rpx;
	}
	
	.mt-46 {
	  margin-top: 91.76rpx;
	}
	
	.ml-48 {
	  margin-left: 95.74rpx;
	}
	
	.mt-48 {
	  margin-top: 95.74rpx;
	}
	
	.ml-50 {
	  margin-left: 99.73rpx;
	}
	
	.mt-50 {
	  margin-top: 99.73rpx;
	}
	
	.ml-52 {
	  margin-left: 103.72rpx;
	}
	
	.mt-52 {
	  margin-top: 103.72rpx;
	}
	
	.ml-54 {
	  margin-left: 107.71rpx;
	}
	
	.mt-54 {
	  margin-top: 107.71rpx;
	}
	
	.ml-56 {
	  margin-left: 111.7rpx;
	}
	
	.mt-56 {
	  margin-top: 111.7rpx;
	}
	
	.ml-58 {
	  margin-left: 115.69rpx;
	}
	
	.mt-58 {
	  margin-top: 115.69rpx;
	}
	
	.ml-60 {
	  margin-left: 119.68rpx;
	}
	
	.mt-60 {
	  margin-top: 119.68rpx;
	}
	
	.ml-62 {
	  margin-left: 123.67rpx;
	}
	
	.mt-62 {
	  margin-top: 123.67rpx;
	}
	
	.ml-64 {
	  margin-left: 127.66rpx;
	}
	
	.mt-64 {
	  margin-top: 127.66rpx;
	}
	
	.ml-66 {
	  margin-left: 131.65rpx;
	}
	
	.mt-66 {
	  margin-top: 131.65rpx;
	}
	
	.ml-68 {
	  margin-left: 135.64rpx;
	}
	
	.mt-68 {
	  margin-top: 135.64rpx;
	}
	
	.ml-70 {
	  margin-left: 139.63rpx;
	}
	
	.mt-70 {
	  margin-top: 139.63rpx;
	}
	
	.ml-72 {
	  margin-left: 143.62rpx;
	}
	
	.mt-72 {
	  margin-top: 143.62rpx;
	}
	
	.ml-74 {
	  margin-left: 147.61rpx;
	}
	
	.mt-74 {
	  margin-top: 147.61rpx;
	}
	
	.ml-76 {
	  margin-left: 151.6rpx;
	}
	
	.mt-76 {
	  margin-top: 151.6rpx;
	}
	
	.ml-78 {
	  margin-left: 155.59rpx;
	}
	
	.mt-78 {
	  margin-top: 155.59rpx;
	}
	
	.ml-80 {
	  margin-left: 159.57rpx;
	}
	
	.mt-80 {
	  margin-top: 159.57rpx;
	}
	
	.ml-82 {
	  margin-left: 163.56rpx;
	}
	
	.mt-82 {
	  margin-top: 163.56rpx;
	}
	
	.ml-84 {
	  margin-left: 167.55rpx;
	}
	
	.mt-84 {
	  margin-top: 167.55rpx;
	}
	
	.ml-86 {
	  margin-left: 171.54rpx;
	}
	
	.mt-86 {
	  margin-top: 171.54rpx;
	}
	
	.ml-88 {
	  margin-left: 175.53rpx;
	}
	
	.mt-88 {
	  margin-top: 175.53rpx;
	}
	
	.ml-90 {
	  margin-left: 179.52rpx;
	}
	
	.mt-90 {
	  margin-top: 179.52rpx;
	}
	
	.ml-92 {
	  margin-left: 183.51rpx;
	}
	
	.mt-92 {
	  margin-top: 183.51rpx;
	}
	
	.ml-94 {
	  margin-left: 187.5rpx;
	}
	
	.mt-94 {
	  margin-top: 187.5rpx;
	}
	
	.ml-96 {
	  margin-left: 191.49rpx;
	}
	
	.mt-96 {
	  margin-top: 191.49rpx;
	}
	
	.ml-98 {
	  margin-left: 195.48rpx;
	}
	
	.mt-98 {
	  margin-top: 195.48rpx;
	}
	
	.ml-100 {
	  margin-left: 199.47rpx;
	}
	
	.mt-100 {
	  margin-top: 199.47rpx;
	}
	
	.mt-29 {
	  margin-top: 57.85rpx;
	}
	.mt-19 {
	  margin-top: 35rpx;
	}
	.mt-21 {
	  margin-top: 30rpx;
	}
	.mt-25 {
	  margin-top: 169.87rpx;
	}
	.ml-7 {
	  margin-left: 13.96rpx;
	}
	
	.group {
	  height: 1176.86rpx;
	}
	.section {
	  padding: 173.78rpx 0 570.48rpx;
	  background-color: #9df2ed70;
	}
	.image {
	  width: 219.41rpx;
	  height: 197.47rpx;
	}
	.text {
	  color: #999999;
	  font-size: 19.95rpx;
	  font-family: HarmonyOSSansSC;
	  line-height: 18.55rpx;
	}
	.section_2 {
	  margin: -448.8rpx 37.9rpx 0 45.88rpx;
	  padding: 55.85rpx 13.96rpx 103.72rpx 51.86rpx;
	  background-color: #ffffff;
	  border-radius: 25.93rpx;
	  box-shadow: 0rpx 3.99rpx 39.89rpx #00000033;
	}
	.group_2 {
	  padding-bottom: 27.93rpx;
	  border-bottom: solid 1.99rpx #e6e6e6;
	}
	.font {
	  font-size: 29.92rpx;
	  font-family: HarmonyOSSansSC;
	  line-height: 27rpx;
	  color: #5b5e63;
	}
	.text_2 {
	  font-size: 27.93rpx;
	  line-height: 25.89rpx;
	}
	.group_3 {
	  margin-top: 55.85rpx;
	  padding-bottom: 23.94rpx;
	  border-bottom: solid 1.99rpx #e6e6e6;
	}
	.text_4 {
	  font-size: 27.93rpx;
	  line-height: 25.67rpx;
	}
	.group_4 {
	  margin-top: 83.78rpx;
	  padding-bottom: 7.98rpx;
	  border-bottom: solid 1.99rpx #e6e6e6;
	}
	.text_5 {
	  font-size: 27.93rpx;
	  line-height: 30rpx;
	}
	.font_2 {
	  font-size: 27rpx;
	  font-family: HarmonyOSSansSC;
	  line-height: 30rpx;
	  color: #999999;
	}
	.text_3 {
	  line-height: 34rpx;
	}
	.text-wrapper {
	  margin-right: 11.97rpx;
	  margin-top: 19.95rpx;
	  padding: 19.95rpx 0;
	  background-color: #ffa64d;
	  border-radius: 57.85rpx;
	  width: 155.59rpx;
	  height: 71.81rpx;
	}
	.text_6 {
	  color: #ffffff;
	  font-size: 31.91rpx;
	  font-family: SourceHanSansCN;
	  line-height: 29.58rpx;
	}
	.text-wrapper_2 {
	  margin-top: -57.85rpx;
	  padding: 39.89rpx 0 43.88rpx;
	  background-color: #ffa64d;
	  border-radius: 57.85rpx;
	  width: 279.26rpx;
	}
	.text_7 {
	  color: #ffffff;
	  font-size: 35.9rpx;
	  font-family: HarmonyOSSansSC;
	  line-height: 33.25rpx;
	}
	.font_3 {
	  font-size: 23.94rpx;
	  font-family: HarmonyOSSansSC;
	  line-height: 27.63rpx;
	}
	.text_8 {
	  color: #bdc4ce;
	  line-height: 27.93rpx;
	}
	.text_9 {
	  color: #ff8000;
	  line-height: 27.93rpx;
	}
</style>