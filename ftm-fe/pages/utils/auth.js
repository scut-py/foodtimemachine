const TOKEN_KEYS = ["token", "AUTH_TOKEN"];
const TOKEN_EXPIRE_KEY = "TOKEN_EXPIRE_AT";
const DEFAULT_TOKEN_TTL_MS = 7 * 24 * 60 * 60 * 1000;

const safeGetStorage = (key) => {
	try {
		return uni.getStorageSync(key);
	} catch (error) {
		console.warn("getStorageSync fail:", error);
		return "";
	}
};

const safeSetStorage = (key, value) => {
	try {
		uni.setStorageSync(key, value);
	} catch (error) {
		console.warn("setStorageSync fail:", error);
	}
};

const safeRemoveStorage = (key) => {
	try {
		uni.removeStorageSync(key);
	} catch (error) {
		console.warn("removeStorageSync fail:", error);
	}
};

export const persistAuthToken = (token, ttlMs = DEFAULT_TOKEN_TTL_MS) => {
	if (!token) return;
	TOKEN_KEYS.forEach((key) => safeSetStorage(key, token));
	safeSetStorage(TOKEN_EXPIRE_KEY, Date.now() + ttlMs);
};

export const clearAuthToken = () => {
	TOKEN_KEYS.forEach((key) => safeRemoveStorage(key));
	safeRemoveStorage(TOKEN_EXPIRE_KEY);
};

const readStoredToken = () => {
	for (const key of TOKEN_KEYS) {
		const cached = safeGetStorage(key);
		if (cached) {
			return cached;
		}
	}
	return "";
};

const readExpireTimestamp = () => {
	const raw = safeGetStorage(TOKEN_EXPIRE_KEY);
	const parsed = Number(raw);
	return Number.isFinite(parsed) ? parsed : 0;
};

export const getValidToken = () => {
	const token = readStoredToken();
	if (!token) return "";
	const expireAt = readExpireTimestamp();
	if (!expireAt || Date.now() > expireAt) {
		clearAuthToken();
		return "";
	}
	return token;
};

