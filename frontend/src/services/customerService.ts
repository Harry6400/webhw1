import axios from "axios";
import type { Customer, CustomerPayload } from "../types/customer";

const request = axios.create({
  baseURL: "http://localhost:8080/api",
  timeout: 10000
});

export async function fetchCustomers(keyword = ""): Promise<Customer[]> {
  const response = await request.get<Customer[]>("/customers", {
    params: keyword ? { keyword } : {}
  });
  return response.data;
}

export async function createCustomer(payload: CustomerPayload): Promise<Customer> {
  const response = await request.post<Customer>("/customers", payload);
  return response.data;
}

export async function updateCustomer(id: number, payload: CustomerPayload): Promise<Customer> {
  const response = await request.put<Customer>(`/customers/${id}`, payload);
  return response.data;
}

export async function deleteCustomer(id: number): Promise<void> {
  await request.delete(`/customers/${id}`);
}
