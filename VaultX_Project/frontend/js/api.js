const API_URL = "http://localhost:8000/api";

class VaultAPI {
    static async register(username, password) {
        return this._post(`${API_URL}/register`, { username, password });
    }

    static async login(username, password) {
        return this._post(`${API_URL}/login`, { username, password });
    }

    static async verifyOtp(username, otp) {
        return this._post(`${API_URL}/otp`, { username, otp });
    }

    static async resendOtp(username) {
        return this._post(`${API_URL}/resend-otp`, { username });
    }

    static async getVault(username) {
        const response = await fetch(`${API_URL}/vault?username=${encodeURIComponent(username)}`);
        if (!response.ok) throw new Error("Failed to fetch vault");
        return response.json();
    }

    static async getAuditLogs(username) {
        const response = await fetch(`${API_URL}/audit?username=${encodeURIComponent(username)}`);
        if (!response.ok) throw new Error("Failed to fetch logs");
        return response.json();
    }

    static async addPassword(username, site, siteUser, sitePass) {
        return this._post(`${API_URL}/add`, { username, site, siteUser, sitePass });
    }

    static async decrypt(username, encryptedPassword, encryptedAesKey) {
        return this._post(`${API_URL}/decrypt`, { username, encryptedPassword, encryptedAesKey });
    }

    static async _post(url, body) {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "Request failed");
        return data;
    }
}
