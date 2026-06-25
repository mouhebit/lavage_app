export interface UserProfile {
  id: number;
  username: string;
  email: string;
  fullName: string;
  phone: string;
  avatarUrl: string;
  loyaltyPoints: number;
  roles: string[];
}
