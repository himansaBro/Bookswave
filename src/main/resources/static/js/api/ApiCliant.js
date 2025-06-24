const BASE_URL = "http://localhost:8080/api/v1";

export default class ApiCliant {
  static async get(endpoint) {
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json"
      },
      credentials: 'include' // important if using session cookies
    });

    return await this.handleResponse(response);
  }

  static async post(endpoint, body) {
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(body),
      credentials: 'include'
    });

    return await this.handleResponse(response);
  }

  static async put(endpoint, body) {
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(body),
      credentials: 'include'
    });

    return await this.handleResponse(response);
  }

  static async delete(endpoint) {
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json"
      },
      credentials: 'include'
    });

    return await this.handleResponse(response);
  }

  static async login(loginData) {
    return await this.post("/Session", loginData);
  }

  static async logout() {
    return await this.delete("/Session");
  }

  static async getCurrentUser() {
    return await this.get("/Session");
  }

  static async handleResponse(response) {
    let data;
    try {
      data = await response.json();
    } catch (e) {
      throw new Error("Failed to parse response");
    }

    if (!response.ok) {
      throw new Error(data.message || "An error occurred");
    }

    return data;
  }
}