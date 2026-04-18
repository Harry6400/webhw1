import axios from "axios";
const request = axios.create({
    baseURL: "http://localhost:8080/api",
    timeout: 10000
});
export async function fetchCustomers(keyword = "") {
    const response = await request.get("/customers", {
        params: keyword ? { keyword } : {}
    });
    return response.data;
}
export async function createCustomer(payload) {
    const response = await request.post("/customers", payload);
    return response.data;
}
export async function updateCustomer(id, payload) {
    const response = await request.put(`/customers/${id}`, payload);
    return response.data;
}
export async function deleteCustomer(id) {
    await request.delete(`/customers/${id}`);
}
