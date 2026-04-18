export interface Customer {
  id: number;
  name: string;
  phone: string;
  email: string;
  company: string;
  level: string;
  remark: string;
  createdAt: string;
  updatedAt: string;
}

export interface CustomerPayload {
  name: string;
  phone: string;
  email: string;
  company: string;
  level: string;
  remark: string;
}
