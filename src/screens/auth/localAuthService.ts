// Local Offline Authentication Service
// Cryptographic salted SHA-256 password hashing and client-side database simulation

export interface LocalUser {
  id: string;
  name: string;
  identifier: string; // email or mobile
  passwordHash: string;
  salt: string;
  role: 'CITIZEN' | 'ADMIN' | 'COLLECTOR';
  createdAt: number;
}

export interface UserSession {
  isLoggedIn: boolean;
  user: LocalUser | null;
}

const USERS_STORAGE_KEY = 'civicloop_local_users_db';
const SESSION_STORAGE_KEY = 'civicloop_local_session';

async function sha256(str: string): Promise<string> {
  const msgUint8 = new TextEncoder().encode(str);
  const hashBuffer = await crypto.subtle.digest('SHA-256', msgUint8);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map(b => b.toString(16).padStart(2, '0')).join('');
}

function generateSalt(): string {
  const array = new Uint8Array(16);
  crypto.getRandomValues(array);
  return Array.from(array, byte => ('0' + (byte & 0xFF).toString(16)).slice(-2)).join('');
}

function getUsers(): LocalUser[] {
  try {
    const raw = localStorage.getItem(USERS_STORAGE_KEY);
    if (!raw) {
      // Default demo seed user with salted hash (test user for convenience)
      const seedSalt = '4f8b2d1a3e9c6f7a';
      const seedUser: LocalUser = {
        id: 'usr_demo_01',
        name: 'Demo Citizen',
        identifier: 'citizen@civicloop.org',
        salt: seedSalt,
        passwordHash: 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', // Placeholder, will be replaced on register
        role: 'CITIZEN',
        createdAt: Date.now()
      };
      return [];
    }
    return JSON.parse(raw);
  } catch (e) {
    return [];
  }
}

function saveUsers(users: LocalUser[]): void {
  localStorage.setItem(USERS_STORAGE_KEY, JSON.stringify(users));
}

export const localAuthService = {
  getSession(): UserSession {
    try {
      const raw = localStorage.getItem(SESSION_STORAGE_KEY);
      if (raw) {
        return JSON.parse(raw);
      }
    } catch (e) {
      // fallback
    }
    return { isLoggedIn: false, user: null };
  },

  setSession(user: LocalUser | null): void {
    if (user) {
      localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify({ isLoggedIn: true, user }));
    } else {
      localStorage.removeItem(SESSION_STORAGE_KEY);
    }
  },

  async register(name: string, identifier: string, password: string): Promise<{ success: boolean; user?: LocalUser; error?: string }> {
    const cleanId = identifier.trim().toLowerCase();
    const users = getUsers();

    if (users.some(u => u.identifier.toLowerCase() === cleanId)) {
      return { success: false, error: 'An account with this email or mobile number already exists.' };
    }

    const salt = generateSalt();
    const passwordHash = await sha256(`${password}:${salt}`);

    const newUser: LocalUser = {
      id: `usr_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`,
      name: name.trim(),
      identifier: cleanId,
      passwordHash,
      salt,
      role: 'CITIZEN',
      createdAt: Date.now()
    };

    users.push(newUser);
    saveUsers(users);
    this.setSession(newUser);

    return { success: true, user: newUser };
  },

  async login(identifier: string, password: string): Promise<{ success: boolean; user?: LocalUser; error?: string }> {
    const cleanId = identifier.trim().toLowerCase();
    const users = getUsers();

    const user = users.find(u => u.identifier.toLowerCase() === cleanId);
    if (!user) {
      return { success: false, error: 'Account not found. Please create an account first.' };
    }

    const computedHash = await sha256(`${password}:${user.salt}`);
    if (computedHash !== user.passwordHash) {
      return { success: false, error: 'Incorrect password. Please try again.' };
    }

    this.setSession(user);
    return { success: true, user };
  },

  async resetPassword(identifier: string, newPassword: string): Promise<{ success: boolean; error?: string }> {
    const cleanId = identifier.trim().toLowerCase();
    const users = getUsers();

    const userIndex = users.findIndex(u => u.identifier.toLowerCase() === cleanId);
    if (userIndex === -1) {
      return { success: false, error: 'Account not found for verification.' };
    }

    const newSalt = generateSalt();
    const newHash = await sha256(`${newPassword}:${newSalt}`);

    users[userIndex].salt = newSalt;
    users[userIndex].passwordHash = newHash;
    saveUsers(users);

    return { success: true };
  },

  logout(): void {
    this.setSession(null);
  }
};
