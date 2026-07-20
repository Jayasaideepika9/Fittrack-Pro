import { useEffect, useMemo, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from "recharts";
import { useAppState } from "./state/AppStateContext";

const API_BASE = "http://localhost:8080";
const NOTIFICATION_API_BASE = "http://localhost:8087";
const today = new Date().toISOString().slice(0, 10);
const PIE_COLORS = ["#1d6584", "#2ab08b", "#f4b46c", "#dd7b6b", "#8ea7d8"];

const emptyAuthForm = {
  name: "",
  email: "",
  password: "",
  role: "USER",
  personalUse: true,
  trainerCode: "",
  gymCode: "",
  membershipPlanId: "",
  age: "",
  height: "",
  weight: "",
  fitnessGoal: "",
  experienceYears: "",
  specialization: "",
  rating: ""
};

const emptyProfileForm = {
  name: "",
  email: "",
  age: "",
  height: "",
  weight: "",
  fitnessGoal: "",
  assignedTrainerId: null,
  assignedTrainerCode: "",
  assignedTrainerName: "",
  personalUse: true,
  gymName: "",
  gymCode: ""
};

const emptyDietForm = {
  foodName: "",
  quantity: "",
  date: today
};

const emptyWorkoutPlanForm = {
  userId: "",
  workoutName: "",
  description: "",
  duration: "",
  difficulty: "MEDIUM",
  assignedDate: today,
  category: "",
  mainMuscleTarget: "",
  estimatedCaloriesBurned: "",
  equipmentNeeded: ""
};

const emptyDietPlanForm = {
  userId: "",
  planName: "",
  description: "",
  targetCalories: "",
  assignedDate: today
};

const emptyForgotPasswordForm = {
  email: "",
  resetCode: "",
  newPassword: ""
};

const emptyAdminAccountForm = {
  id: "",
  name: "",
  email: "",
  password: "",
  role: "USER",
  gymCode: "",
  experienceYears: "",
  specialization: "",
  rating: "",
  trainerApproved: true
};

const emptyAdminGymForm = {
  gymName: "",
  gymCode: "",
  address: "",
  contact: "",
  description: "",
  facilities: "",
  active: true
};

const emptyMembershipPlanForm = {
  id: "",
  name: "",
  amount: "",
  durationMonths: "",
  active: true
};

const membershipDisplayPrices = {
  basic: 499,
  standard: 899,
  premium: 1299,
  elite: 1599
};

const emptySupportForm = {
  name: "",
  email: "",
  subject: "",
  message: ""
};

function App() {
  const [authMode, setAuthMode] = useState("login");
  const { session, setSession, currentSection, setCurrentSection, status, setStatus } = useAppState();
  const [selectedDate, setSelectedDate] = useState(today);
  const [viewedUserId, setViewedUserId] = useState("");
  const [loading, setLoading] = useState(false);
  const [users, setUsers] = useState([]);
  const [trainerOptions, setTrainerOptions] = useState([]);
  const [gymOptions, setGymOptions] = useState([]);
  const [adminAccounts, setAdminAccounts] = useState([]);
  const [adminGyms, setAdminGyms] = useState([]);
  const [membershipPlans, setMembershipPlans] = useState([]);
  const [adminMembershipPlans, setAdminMembershipPlans] = useState([]);
  const [membershipStatus, setMembershipStatus] = useState(null);
  const [supportQueries, setSupportQueries] = useState([]);
  const [profile, setProfile] = useState(null);
  const [dailyAnalytics, setDailyAnalytics] = useState(null);
  const [weeklyAnalytics, setWeeklyAnalytics] = useState(null);
  const [workouts, setWorkouts] = useState([]);
  const [dietPlans, setDietPlans] = useState([]);
  const [dietPlanCompletions, setDietPlanCompletions] = useState([]);
  const [selectedWorkoutId, setSelectedWorkoutId] = useState("");
  const [foodCatalog, setFoodCatalog] = useState(defaultFoodCatalog);
  const [workoutCatalog, setWorkoutCatalog] = useState(defaultWorkoutCatalog);
  const [notifications, setNotifications] = useState([]);
  const [notificationUnavailable, setNotificationUnavailable] = useState(false);
  const [authForm, setAuthForm] = useState(emptyAuthForm);
  const [adminAccountForm, setAdminAccountForm] = useState(emptyAdminAccountForm);
  const [adminGymForm, setAdminGymForm] = useState(emptyAdminGymForm);
  const [membershipPlanForm, setMembershipPlanForm] = useState(emptyMembershipPlanForm);
  const [forgotPasswordForm, setForgotPasswordForm] = useState(emptyForgotPasswordForm);
  const [profileForm, setProfileForm] = useState(emptyProfileForm);
  const [dietForm, setDietForm] = useState(emptyDietForm);
  const [dietLookup, setDietLookup] = useState(null);
  const [workoutPlanForm, setWorkoutPlanForm] = useState(emptyWorkoutPlanForm);
  const [dietPlanForm, setDietPlanForm] = useState(emptyDietPlanForm);
  const [supportForm, setSupportForm] = useState(emptySupportForm);
  const [showForgotPassword, setShowForgotPassword] = useState(false);
  const [isEditingProfile, setIsEditingProfile] = useState(false);
  const [upiPaymentRequest, setUpiPaymentRequest] = useState(null);
  const [upiReference, setUpiReference] = useState("");
  const [upiPaymentResolver, setUpiPaymentResolver] = useState(null);

  useEffect(() => {
    fetchTrainerOptions();
    fetchGymOptions();
    fetchMembershipPlans();
  }, []);

  useEffect(() => {
    if (authMode === "register" && authForm.role === "USER" && !authForm.personalUse) {
      fetchTrainerOptions(authForm.gymCode);
    }
  }, [authMode, authForm.role, authForm.personalUse, authForm.gymCode]);

  useEffect(() => {
    setDietForm((current) => ({ ...current, date: selectedDate }));
    setWorkoutPlanForm((current) => ({ ...current, assignedDate: selectedDate }));
    setDietPlanForm((current) => ({ ...current, assignedDate: selectedDate }));
  }, [selectedDate]);

  useEffect(() => {
    if (!session) {
      return;
    }
    if (session.role === "TRAINER" && session.trainerApproved === false) {
      setCurrentSection("home");
      return;
    }
    loadCatalogs();
    setSupportForm((current) => ({
      ...current,
      name: session.name || "",
      email: session.email || ""
    }));
    if (session.role === "ADMIN") {
      fetchAdminAccounts();
    } else if (session.role === "TRAINER") {
      fetchAssignedUsers(session.id);
    } else {
      setViewedUserId(String(session.id));
      fetchMembershipStatus(session.id);
    }
  }, [session]);

  useEffect(() => {
    if (!session || session.role === "ADMIN" || !viewedUserId) {
      return;
    }
    loadDashboard(viewedUserId, selectedDate);
  }, [session, viewedUserId, selectedDate]);

  const navigationItems = useMemo(() => {
    const base = [
      { key: "home", label: "Home" },
      { key: "profile", label: "Profile" },
      { key: "workouts", label: "Workout Log" },
      { key: "diet", label: "Diet Log" },
      { key: "support", label: "Support" },
      { key: "notifications", label: "Notifications" }
    ];
    if (session?.role === "USER" && (membershipStatus?.gymMember || profile?.personalUse === false)) {
      base.splice(2, 0, { key: "membership", label: "Membership" });
    }
    if (session?.role === "TRAINER") {
      base.push({ key: "trainer-center", label: "Trainer Center" });
    }
    if (session?.role === "ADMIN") {
      return [
        { key: "admin", label: "Admin Panel" },
        { key: "support", label: "Support" }
      ];
    }
    return base;
  }, [session, membershipStatus?.gymMember, profile?.personalUse]);

  const weeklyProgress = weeklyAnalytics?.progress ?? [];
  const viewedUser = users.find((item) => String(item.id) === String(viewedUserId));
  const isOwnDashboard = session?.id && String(session.id) === String(viewedUserId);
  const completedDietPlanIds = useMemo(() => new Set(
    dietPlanCompletions
      .filter((completion) => completion.completed && completion.date === selectedDate)
      .map((completion) => completion.dietPlanId)
  ), [dietPlanCompletions, selectedDate]);
  const filteredTrainerOptions = useMemo(() => {
    if (!authForm.gymCode) {
      return [];
    }
    return trainerOptions.filter((trainer) => normalizeCode(trainer.gymCode) === normalizeCode(authForm.gymCode));
  }, [authForm.gymCode, trainerOptions]);
  const hasStartedAuthDetails = Boolean(
    authForm.name.trim()
      || authForm.email.trim()
      || authForm.age
      || authForm.height
      || authForm.weight
      || authForm.fitnessGoal.trim()
      || authForm.trainerCode.trim()
      || authForm.gymCode.trim()
  );
  const passwordMeetsPolicy = validatePasswordPolicy(authForm.password);
  const trainerApprovalPending = session?.role === "TRAINER" && session.trainerApproved === false;
  async function api(path, options = {}) {
    const headers = {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...(options.headers || {})
    };
    if (session?.token && !options.skipAuth) {
      headers.Authorization = `Bearer ${session.token}`;
    }

    const response = await fetchWithRetry(`${API_BASE}${path}`, {
      ...options,
      headers
    }, options.retries ?? 1);

    if (!response.ok) {
      throw new Error(await buildErrorMessage(response));
    }

    if (response.status === 204) {
      return null;
    }

    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
      return response.json();
    }
    return response.text();
  }

  async function notificationApi(path, options = {}) {
    try {
      return await api(path, options);
    } catch (gatewayError) {
      const headers = {
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...(options.headers || {})
      };
      if (session?.token) {
        headers.Authorization = `Bearer ${session.token}`;
      }

      const response = await fetchWithRetry(`${NOTIFICATION_API_BASE}${path}`, {
        ...options,
        headers
      }, options.retries ?? 1);

      if (!response.ok) {
        throw new Error(await buildErrorMessage(response));
      }

      if (response.status === 204) {
        return null;
      }

      const contentType = response.headers.get("content-type") || "";
      if (contentType.includes("application/json")) {
        return response.json();
      }
      return response.text();
    }
  }

  async function fetchWithRetry(url, options, retries) {
    let lastError;
    for (let attempt = 0; attempt <= retries; attempt++) {
      try {
        return await fetch(url, options);
      } catch (error) {
        lastError = error;
        if (attempt < retries) {
          await delay(350 * (attempt + 1));
        }
      }
    }
    throw lastError;
  }

  function delay(milliseconds) {
    return new Promise((resolve) => setTimeout(resolve, milliseconds));
  }

  async function buildErrorMessage(response) {
    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
      const payload = await response.json();
      if (payload?.message) {
        return normalizeErrorMessage(payload.message);
      }
      if (response.status === 503) {
        return "Requested service is unavailable. Please verify the related microservice is running.";
      }
      if (payload?.error) {
        return normalizeErrorMessage(payload.error);
      }
    }
    const text = await response.text();
    return normalizeErrorMessage(text || `Request failed with status ${response.status}`);
  }

  function normalizeErrorMessage(message) {
    const text = String(message || "");
    const lower = text.toLowerCase();
    if (lower.includes("email") && (lower.includes("already") || lower.includes("registered") || lower.includes("duplicate"))) {
      return "Email already exists.";
    }
    if (lower.includes("execution failed") && lower.includes("authcontroller.register")) {
      return "Email already exists.";
    }
    if (lower.includes("internal server error")) {
      return "The request could not be completed. Check the entered details and make sure the required service is running.";
    }
    if (lower.includes("mail") || lower.includes("smtp")) {
      return "Email service is not available right now. Please try again later.";
    }
    if (lower.includes("bad credentials") || lower.includes("invalid email or password")) {
      return "Invalid email or password.";
    }
    return text || "Request failed.";
  }

  function showStatus(message, tone = "info") {
    setStatus({ message, tone, section: currentSection });
  }

  function showGlobalStatus(message, tone = "info") {
    setStatus({ message, tone, section: "home" });
  }

  function switchAuthMode(nextMode) {
    setAuthMode(nextMode);
    setStatus(null);
    setShowForgotPassword(false);
  }

  function shouldShowStatus() {
    return status && status.section === currentSection;
  }

  async function fetchAssignedUsers(trainerId) {
    try {
      const data = await api(`/users/trainer/${trainerId}`);
      setUsers(data);
      if (data.length > 0) {
        setViewedUserId(String(data[0].id));
      } else {
        setViewedUserId(String(session.id));
      }
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function fetchTrainerOptions(gymCode = "") {
    try {
      const query = gymCode ? `?gymCode=${encodeURIComponent(gymCode)}` : "";
      const response = await fetchWithRetry(`${API_BASE}/auth/trainers${query}`, {}, 1);
      if (response.ok) {
        setTrainerOptions(await response.json());
      }
    } catch (_error) {
      setTrainerOptions([]);
    }
  }

  async function fetchGymOptions() {
    try {
      const response = await fetchWithRetry(`${API_BASE}/auth/gyms`, {}, 1);
      if (response.ok) {
        setGymOptions(resolveGymOptions(await response.json()));
        return;
      }
    } catch (_error) {
      // Use local defaults while the backend/gateway is starting so signup is not blocked.
    }
    setGymOptions(defaultGymOptions());
  }

  async function fetchMembershipPlans() {
    try {
      const response = await fetchWithRetry(`${API_BASE}/auth/membership-plans`, {}, 1);
      if (response.ok) {
        setMembershipPlans(await response.json());
      }
    } catch (_error) {
      setMembershipPlans([]);
    }
  }

  async function fetchMembershipStatus(userId) {
    try {
      const statusData = await api(`/auth/membership/status/${userId}`);
      setMembershipStatus(statusData);
      if (statusData?.gymMember && !statusData?.active) {
        setCurrentSection("membership");
      }
    } catch (_error) {
      setMembershipStatus(null);
    }
  }

  async function loadCatalogs() {
    const [foodCatalogResult, workoutCatalogResult] = await Promise.allSettled([
      api("/diet/nutrition/catalog"),
      api("/workouts/catalog")
    ]);

    setFoodCatalog(resolveCatalog(foodCatalogResult, defaultFoodCatalog()));
    setWorkoutCatalog(resolveCatalog(workoutCatalogResult, defaultWorkoutCatalog()));
  }

  async function fetchAdminAccounts() {
    try {
      const [accountsData, gymsData, membershipPlanData] = await Promise.all([
        api("/auth/admin/accounts"),
        api("/auth/admin/gyms"),
        api("/auth/admin/membership-plans")
      ]);
      setAdminAccounts(accountsData);
      setAdminGyms(gymsData);
      setAdminMembershipPlans(membershipPlanData);
      setMembershipPlans(membershipPlanData.filter((plan) => plan.active));
      setGymOptions(gymsData);
      try {
        setSupportQueries(await notificationApi("/notifications/support-queries"));
      } catch (_error) {
        setSupportQueries([]);
      }
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function loadDashboard(userId, date) {
    setLoading(true);
    try {
      const weekStart = computeWeekStart(date);
      const [profileData, dailyData, weeklyData, dailyDietData, weeklyDietData, workoutData, dietPlanData,
        dietPlanCompletionData] = await Promise.all([
        api(`/users/${userId}`),
        api(`/analytics/user/${userId}/daily?date=${date}`),
        api(`/analytics/user/${userId}/weekly?startDate=${weekStart}`),
        api(`/diet/user/${userId}/totalCalories?date=${date}`),
        api(`/diet/user/${userId}/weekly?startDate=${weekStart}&endDate=${addDays(weekStart, 6)}`),
        api(`/workouts/user/${userId}?date=${date}`),
        api(`/diet/user/${userId}/plans?date=${date}`),
        api(`/diet/user/${userId}/plan-completions`)
      ]);
      setProfile(profileData);
      setProfileForm({
        name: profileData?.name || "",
        email: profileData?.email || "",
        age: profileData?.age ?? "",
        height: profileData?.height ?? "",
        weight: profileData?.weight ?? "",
        fitnessGoal: profileData?.fitnessGoal || "",
        assignedTrainerId: profileData?.assignedTrainerId ?? null,
        assignedTrainerCode: profileData?.assignedTrainerCode || "",
        assignedTrainerName: profileData?.assignedTrainerName || "",
        personalUse: profileData?.personalUse ?? true,
        gymName: profileData?.gymName || "",
        gymCode: profileData?.gymCode || ""
      });
      setIsEditingProfile(false);
      setDailyAnalytics(mergeDailyDietTotals(dailyData, dailyDietData));
      setWeeklyAnalytics(mergeWeeklyDietTotals(weeklyData, weeklyDietData));
      setWorkouts(workoutData);
      setSelectedWorkoutId(workoutData.length > 0 ? String(workoutData[0].id) : "");
      setDietPlans(dietPlanData);
      setDietPlanCompletions(dietPlanCompletionData);
      await loadCatalogs();
      await loadNotifications(userId);
    } catch (error) {
      showStatus(error.message, "error");
    } finally {
      setLoading(false);
    }
  }

  async function loadNotifications(userId) {
    try {
      const ids = session?.role === "TRAINER"
        ? [...new Set([String(session.id), String(userId)])]
        : [String(userId)];
      const notificationGroups = await Promise.all(ids.map((id) => notificationApi(`/notifications/user/${id}`)));
      const notificationData = notificationGroups.flat().sort((first, second) =>
        String(second.createdAt || "").localeCompare(String(first.createdAt || ""))
      );
      setNotifications(notificationData);
      setNotificationUnavailable(false);
    } catch (_error) {
      setNotifications([]);
      setNotificationUnavailable(true);
    }
  }

  async function handleAuthSubmit(event) {
    event.preventDefault();
    setLoading(true);
    try {
      if (authMode === "register" && !validatePasswordPolicy(authForm.password)) {
        throw new Error("Password must include one uppercase letter, one number, and one special character.");
      }
      const path = authMode === "login" ? "/auth/login" : "/auth/register";
      const payload =
        authMode === "login"
          ? { email: authForm.email, password: authForm.password }
          : {
              name: authForm.name,
              email: authForm.email,
              password: authForm.password,
              role: authForm.role,
              personalUse: authForm.role === "USER" ? authForm.personalUse : true,
              trainerCode: authForm.role === "USER" && !authForm.personalUse ? authForm.trainerCode : null,
              gymCode: authForm.role === "TRAINER" || (authForm.role === "USER" && !authForm.personalUse) ? authForm.gymCode : null,
              membershipPlanId: authForm.role === "USER" && !authForm.personalUse ? Number(authForm.membershipPlanId) : null,
              age: authForm.role === "USER" ? numberOrNull(authForm.age) : null,
              height: authForm.role === "USER" ? numberOrNull(authForm.height) : null,
              weight: authForm.role === "USER" ? numberOrNull(authForm.weight) : null,
              fitnessGoal: authForm.role === "USER" ? authForm.fitnessGoal : null,
              experienceYears: authForm.role === "TRAINER" ? numberOrNull(authForm.experienceYears) : null,
              specialization: authForm.role === "TRAINER" ? authForm.specialization : null,
              rating: authForm.role === "TRAINER" ? numberOrNull(authForm.rating) : null
            };

      const result = await fetch(`${API_BASE}${path}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      }).then(async (response) => {
        if (!response.ok) {
          throw new Error(await buildErrorMessage(response));
        }
        return response.json();
      });

      const requiresFirstMembershipPayment = authMode === "register" && result.role === "USER" && !authForm.personalUse;
      if (requiresFirstMembershipPayment) {
        await activateMembership(result.id, authForm.membershipPlanId);
      }
      setSession(result);
      const nextSection = sectionForRole(result.role);
      setCurrentSection(nextSection);
      if (result.role === "TRAINER" && result.trainerApproved === false) {
        window.history.pushState({}, "", "/trainer/pending-approval");
      } else {
        pushRoleRoute(result.role);
      }
      setAuthForm(emptyAuthForm);
      setShowForgotPassword(false);
      setForgotPasswordForm(emptyForgotPasswordForm);
      showGlobalStatus(
        result.role === "TRAINER" && result.trainerApproved === false
          ? "Trainer approval is pending."
          : authMode === "login"
          ? "Logged in successfully."
          : result.role === "TRAINER"
            ? "Trainer account created. Please wait for admin approval."
            : requiresFirstMembershipPayment
              ? "Payment completed. Account created successfully."
              : "Account created successfully.",
        "success"
      );
    } catch (error) {
      showStatus(error.message, "error");
    } finally {
      setLoading(false);
    }
  }

  async function activateMembership(userId, membershipPlanId) {
    if (!membershipPlanId) {
      throw new Error("Choose a membership plan to continue as a gym member.");
    }
    const orderResponse = await fetch(`${API_BASE}/auth/payments/razorpay/order`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId, membershipPlanId: Number(membershipPlanId) })
    }).then(async (response) => {
      if (!response.ok) {
        throw new Error(await buildErrorMessage(response));
      }
      return response.json();
    });

    const verifyPayload = await resolveUpiDemoPayment(orderResponse);
    const statusResponse = await fetch(`${API_BASE}/auth/payments/razorpay/verify`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(verifyPayload)
    }).then(async (response) => {
      if (!response.ok) {
        throw new Error(await buildErrorMessage(response));
      }
      return response.json();
    });
    setMembershipStatus(statusResponse);
  }

  function resolveUpiDemoPayment(order) {
    return new Promise((resolve, reject) => {
      setUpiReference("");
      setUpiPaymentRequest(order);
      setUpiPaymentResolver({ resolve, reject });
    });
  }

  function handleUpiPaymentConfirm(event) {
    event.preventDefault();
    const reference = upiReference.trim();
    if (reference.length < 6) {
      showStatus("Enter the UPI transaction/reference id after paying Rs.1.", "error");
      return;
    }
    upiPaymentResolver?.resolve({
      orderId: upiPaymentRequest.orderId,
      paymentId: reference,
      signature: null
    });
    setUpiPaymentRequest(null);
    setUpiPaymentResolver(null);
    setUpiReference("");
  }

  function handleUpiPaymentCancel() {
    upiPaymentResolver?.reject(new Error("Payment cancelled. Complete the Rs.1 UPI payment to activate membership."));
    setUpiPaymentRequest(null);
    setUpiPaymentResolver(null);
    setUpiReference("");
  }

  async function handleAdminAccountSave(event) {
    event.preventDefault();
    try {
      const payload = {
        name: adminAccountForm.name,
        email: adminAccountForm.email,
        role: adminAccountForm.role,
        password: adminAccountForm.password || null,
        gymCode: adminAccountForm.role === "TRAINER" ? adminAccountForm.gymCode : null,
        experienceYears: adminAccountForm.role === "TRAINER" ? numberOrNull(adminAccountForm.experienceYears) : null,
        specialization: adminAccountForm.role === "TRAINER" ? adminAccountForm.specialization : null,
        rating: adminAccountForm.role === "TRAINER" ? numberOrNull(adminAccountForm.rating) : null,
        trainerApproved: adminAccountForm.role === "TRAINER" ? adminAccountForm.trainerApproved !== false : true
      };
      const isEdit = Boolean(adminAccountForm.id);
      await api(`/auth/admin/accounts${isEdit ? `/${adminAccountForm.id}` : ""}`, {
        method: isEdit ? "PUT" : "POST",
        body: JSON.stringify(payload)
      });
      setAdminAccountForm(emptyAdminAccountForm);
      await fetchAdminAccounts();
      showStatus(isEdit ? "Account updated successfully." : "Account added successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleApproveTrainer(accountId) {
    try {
      await api(`/auth/admin/accounts/${accountId}/approve-trainer`, { method: "PUT" });
      await fetchAdminAccounts();
      showStatus("Trainer approved successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleAdminGymSave(event) {
    event.preventDefault();
    try {
      const isEdit = Boolean(adminGymForm.lockedCode);
      await api(`/auth/admin/gyms${isEdit ? `/${adminGymForm.lockedCode}` : ""}`, {
        method: isEdit ? "PUT" : "POST",
        body: JSON.stringify({
          gymName: adminGymForm.gymName,
          gymCode: adminGymForm.gymCode,
          address: adminGymForm.address,
          contact: adminGymForm.contact,
          description: adminGymForm.description,
          facilities: adminGymForm.facilities,
          active: adminGymForm.active !== false
        })
      });
      setAdminGymForm(emptyAdminGymForm);
      await fetchAdminAccounts();
      showStatus(isEdit ? "Gym updated successfully." : "Gym registered successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleAdminGymDelete(gymCode) {
    try {
      await api(`/auth/admin/gyms/${gymCode}`, { method: "DELETE" });
      await fetchAdminAccounts();
      showStatus("Gym deleted successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleMembershipPlanSave(event) {
    event.preventDefault();
    try {
      const isEdit = Boolean(membershipPlanForm.id);
      await api(`/auth/admin/membership-plans${isEdit ? `/${membershipPlanForm.id}` : ""}`, {
        method: isEdit ? "PUT" : "POST",
        body: JSON.stringify({
          name: membershipPlanForm.name,
          amount: 1,
          durationMonths: Number(membershipPlanForm.durationMonths),
          active: membershipPlanForm.active !== false
        })
      });
      setMembershipPlanForm(emptyMembershipPlanForm);
      await fetchAdminAccounts();
      showStatus("Membership plan saved.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleMembershipPlanDelete(planId) {
    try {
      await api(`/auth/admin/membership-plans/${planId}`, { method: "DELETE" });
      await fetchAdminAccounts();
      showStatus("Membership plan deleted.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleMembershipRenew(planId) {
    try {
      await activateMembership(session.id, planId);
      await fetchMembershipStatus(session.id);
      showStatus("Membership activated successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleAdminAccountDelete(accountId) {
    try {
      await api(`/auth/admin/accounts/${accountId}`, { method: "DELETE" });
      await fetchAdminAccounts();
      showStatus("Account deleted successfully.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleSupportQueryResolve(queryId) {
    try {
      await notificationApi(`/notifications/support-queries/${queryId}/resolve`, { method: "PUT" });
      await fetchAdminAccounts();
      showStatus("Support query marked as resolved.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleProfileUpdate(event) {
    event.preventDefault();
    try {
      await api(`/users/${viewedUserId}`, {
        method: "PUT",
        body: JSON.stringify({
          ...profileForm,
          age: numberOrNull(profileForm.age),
          height: numberOrNull(profileForm.height),
          weight: numberOrNull(profileForm.weight)
        })
      });
      await notifyMany([
        {
          userId: Number(viewedUserId),
          title: "Profile updated",
          message: "Your profile details were updated.",
          type: "PROFILE"
        },
        profileForm.assignedTrainerId && {
          userId: profileForm.assignedTrainerId,
          title: "Member profile updated",
          message: `${profileForm.name || "A member"} updated profile details.`,
          type: "PROFILE"
        }
      ]);
      showStatus("Profile details saved successfully.", "success");
      setIsEditingProfile(false);
      await loadDashboard(viewedUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleForgotPassword(event) {
    event.preventDefault();
    try {
      await api("/auth/forgot-password", {
        method: "POST",
        body: JSON.stringify({ email: forgotPasswordForm.email })
      });
      showStatus("Reset code sent. Check your email inbox.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleResetPassword(event) {
    event.preventDefault();
    try {
      await api("/auth/reset-password", {
        method: "POST",
        body: JSON.stringify(forgotPasswordForm)
      });
      setShowForgotPassword(false);
      setForgotPasswordForm(emptyForgotPasswordForm);
      showStatus("Password updated. You can now log in with the new password.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function lookupNutrition(foodName = dietForm.foodName) {
    if (!foodName.trim()) {
      setDietLookup(null);
      return null;
    }
    try {
      const lookup = await api(`/diet/nutrition/lookup?foodName=${encodeURIComponent(foodName)}`);
      setDietLookup(lookup);
      return lookup;
    } catch (error) {
      setDietLookup(null);
      showStatus(error.message, "error");
      return null;
    }
  }

  function applyFoodSelection(foodName) {
    const selectedFood = foodCatalog.find((food) => food.foodName === foodName);
    setDietForm((current) => ({ ...current, foodName }));
    setDietLookup(selectedFood || null);
  }

  function applyDietPlanSelection(planName) {
    const selectedFood = foodCatalog.find((food) => food.foodName === planName);
    setDietPlanForm((current) => ({
      ...current,
      planName,
      targetCalories: selectedFood
        ? Math.round((selectedFood.servingUnit === "g" || selectedFood.servingUnit === "ml")
          ? selectedFood.caloriesPerUnit * 100
          : selectedFood.caloriesPerUnit)
        : current.targetCalories,
      description: selectedFood
        ? `${selectedFood.category || "Food"}; ${selectedFood.quantityReference}; ${selectedFood.quantityHint}`
        : current.description
    }));
  }

  function applyWorkoutSelection(workoutName) {
    const selectedWorkout = workoutCatalog.find((workout) => workout.workoutName === workoutName);
    setWorkoutPlanForm((current) => ({
      ...current,
      workoutName,
      description: selectedWorkout
        ? selectedWorkout.description || `${selectedWorkout.category} - ${selectedWorkout.mainMuscleTarget}; equipment: ${selectedWorkout.equipmentNeeded}`
        : current.description,
      duration: selectedWorkout?.durationMinutes || current.duration || "30",
      difficulty: selectedWorkout ? normalizeDifficulty(selectedWorkout.difficulty) : current.difficulty,
      category: selectedWorkout?.category || "",
      mainMuscleTarget: selectedWorkout?.defaultSets && selectedWorkout?.defaultReps
        ? `${selectedWorkout.defaultSets} x ${selectedWorkout.defaultReps}`
        : selectedWorkout?.mainMuscleTarget || "",
      estimatedCaloriesBurned: selectedWorkout?.caloriesBurnedPer30Minutes || "",
      equipmentNeeded: selectedWorkout?.equipmentNeeded || ""
    }));
  }

  async function handleDietLog(event) {
    event.preventDefault();
    try {
      const nutrition = dietLookup || (await lookupNutrition());
      if (!nutrition) {
        return;
      }
      await api("/diet/log", {
        method: "POST",
        body: JSON.stringify({
          userId: Number(viewedUserId),
          foodName: dietForm.foodName,
          quantity: Number(dietForm.quantity),
          date: dietForm.date,
          caloriesPerUnit: nutrition.caloriesPerUnit,
          proteinPerUnit: nutrition.proteinPerUnit
        })
      });
      await notifyMany([
        {
          userId: Number(viewedUserId),
          title: "Diet log saved",
          message: `${dietForm.foodName} was added for ${dietForm.date}.`,
          type: "USER_DIET"
        },
        profile?.assignedTrainerId && {
          userId: profile.assignedTrainerId,
          title: "Member diet logged",
          message: `${profile?.name || "A member"} logged ${dietForm.foodName}.`,
          type: "TRAINER_DIET"
        }
      ]);
      setDietForm({ ...emptyDietForm, date: selectedDate });
      setDietLookup(null);
      showStatus("Diet log saved with auto-calculated calories and protein.", "success");
      await loadDashboard(viewedUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleWorkoutComplete(workoutId, reload = true, completionDate = selectedDate) {
    try {
      await api("/workouts/complete", {
        method: "POST",
        body: JSON.stringify({
          userId: Number(viewedUserId),
          workoutId,
          completed: true,
          date: completionDate
        })
      });
      showStatus("Workout marked as completed.", "success");
      if (reload) {
        await loadDashboard(viewedUserId, selectedDate);
      }
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleSelfWorkoutLog(event) {
    event.preventDefault();
    try {
      const workoutPlan = await api("/workouts/create", {
        method: "POST",
        body: JSON.stringify({
          trainerId: session.id,
          userId: session.id,
          workoutName: workoutPlanForm.workoutName,
          description: workoutPlanForm.description || "Self logged workout",
          duration: Number(workoutPlanForm.duration || 30),
          difficulty: workoutPlanForm.difficulty,
          assignedDate: workoutPlanForm.assignedDate,
          category: workoutPlanForm.category,
          mainMuscleTarget: workoutPlanForm.mainMuscleTarget,
          estimatedCaloriesBurned: numberOrNull(workoutPlanForm.estimatedCaloriesBurned),
          equipmentNeeded: workoutPlanForm.equipmentNeeded
        })
      });
      await handleWorkoutComplete(workoutPlan.id, false, workoutPlanForm.assignedDate);
      setWorkoutPlanForm({ ...emptyWorkoutPlanForm, assignedDate: selectedDate });
      showStatus("Workout logged successfully.", "success");
      await loadDashboard(viewedUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleWorkoutPlan(event) {
    event.preventDefault();
    try {
      if (!workoutPlanForm.userId) {
        showStatus("Choose a user before assigning a workout.", "error");
        return;
      }
      const targetUserId = workoutPlanForm.userId;
      await api("/workouts/create", {
        method: "POST",
        body: JSON.stringify({
          trainerId: session.id,
          userId: Number(targetUserId),
          workoutName: workoutPlanForm.workoutName,
          description: workoutPlanForm.description || "",
          duration: Number(workoutPlanForm.duration || 30),
          difficulty: workoutPlanForm.difficulty,
          assignedDate: workoutPlanForm.assignedDate,
          category: workoutPlanForm.category,
          mainMuscleTarget: workoutPlanForm.mainMuscleTarget,
          estimatedCaloriesBurned: numberOrNull(workoutPlanForm.estimatedCaloriesBurned),
          equipmentNeeded: workoutPlanForm.equipmentNeeded
        })
      });
      setWorkoutPlanForm({ ...emptyWorkoutPlanForm, userId: targetUserId, assignedDate: selectedDate });
      setViewedUserId(String(targetUserId));
      showStatus("Workout plan assigned successfully.", "success");
      await loadDashboard(targetUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleDietPlan(event) {
    event.preventDefault();
    try {
      if (!dietPlanForm.userId) {
        showStatus("Choose a user before assigning a diet plan.", "error");
        return;
      }
      const targetUserId = dietPlanForm.userId;
      await api("/diet/plans", {
        method: "POST",
        body: JSON.stringify({
          trainerId: session.id,
          userId: Number(targetUserId),
          planName: dietPlanForm.planName,
          description: dietPlanForm.description || "",
          targetCalories: Number(dietPlanForm.targetCalories || 0),
          assignedDate: dietPlanForm.assignedDate
        })
      });
      setDietPlanForm({ ...emptyDietPlanForm, userId: targetUserId, assignedDate: selectedDate });
      setViewedUserId(String(targetUserId));
      showStatus("Diet plan assigned successfully.", "success");
      await loadDashboard(targetUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function handleDietPlanComplete(dietPlanId) {
    try {
      await api("/diet/plans/complete", {
        method: "POST",
        body: JSON.stringify({
          userId: Number(viewedUserId),
          dietPlanId,
          completed: true,
          date: selectedDate
        })
      });
      showStatus("Diet plan marked as completed.", "success");
      await loadDashboard(viewedUserId, selectedDate);
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function markNotificationRead(notificationId) {
    try {
      await notificationApi(`/notifications/${notificationId}/read`, { method: "PUT" });
      setNotifications((current) => current.filter((notification) => notification.id !== notificationId));
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  async function safeCreateNotification(payload) {
    if (!payload?.userId) {
      return;
    }
    try {
      await notificationApi("/notifications", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    } catch (_error) {
      setNotificationUnavailable(true);
    }
  }

  async function notifyMany(payloads) {
    await Promise.all(payloads.filter(Boolean).map((payload) => safeCreateNotification(payload)));
  }

  async function handleSupportEmail(event) {
    event.preventDefault();
    try {
      await notificationApi("/notifications/email/support", {
        method: "POST",
        body: JSON.stringify(supportForm)
      });
      setSupportForm((current) => ({
        ...current,
        subject: "",
        message: ""
      }));
      showStatus("Support request received. Expect a reply within 2 business days.", "success");
    } catch (error) {
      showStatus(error.message, "error");
    }
  }

  function logout() {
    setSession(null);
    setCurrentSection("home");
    window.history.pushState({}, "", "/");
    setViewedUserId("");
    setUsers([]);
    setAdminAccounts([]);
    setAdminGyms([]);
    setSupportQueries([]);
    setProfile(null);
    setDailyAnalytics(null);
    setWeeklyAnalytics(null);
    setWorkouts([]);
    setDietPlans([]);
    setDietPlanCompletions([]);
    setSelectedWorkoutId("");
    setNotifications([]);
    setNotificationUnavailable(false);
    setDietLookup(null);
    setProfileForm(emptyProfileForm);
    setDietForm(emptyDietForm);
    setWorkoutPlanForm(emptyWorkoutPlanForm);
    setDietPlanForm(emptyDietPlanForm);
    setSupportForm(emptySupportForm);
    setForgotPasswordForm(emptyForgotPasswordForm);
    setAdminAccountForm(emptyAdminAccountForm);
    setAdminGymForm(emptyAdminGymForm);
    setShowForgotPassword(false);
    setIsEditingProfile(false);
    showGlobalStatus("Signed out successfully.", "success");
  }

  function renderUpiPaymentModal() {
    if (!upiPaymentRequest) {
      return null;
    }
    const qrSrc = upiPaymentRequest.qrImageUrl || `/assets/admin-upi-qr.jpeg`;
    return (
      <div className="payment-modal-backdrop" role="dialog" aria-modal="true" aria-label="UPI membership payment">
        <section className="payment-modal">
          <div className="section-head">
            <h2>Pay Rs.1 by UPI</h2>
            <p>Scan the admin QR or open the Rs.1 UPI link, then enter the UPI transaction/reference id.</p>
          </div>
          <div className="payment-grid">
            <div className="payment-qr-card">
              <img src={qrSrc} alt="Admin UPI payment QR code" />
              <a className="inline-action" href={upiPaymentRequest.upiPaymentUri} target="_blank" rel="noreferrer">
                Open UPI app
              </a>
            </div>
            <div className="payment-details">
              <div className="info-strip stacked">
                <div>
                  <span>Payee</span>
                  <strong>{upiPaymentRequest.payeeName || "Jayasai Deepika"}</strong>
                </div>
                <div>
                  <span>UPI ID</span>
                  <strong>{upiPaymentRequest.upiId || "e.jayasaideepika@oksbi"}</strong>
                </div>
                <div>
                  <span>Amount</span>
                  <strong>Rs.{upiPaymentRequest.amount || 1}</strong>
                </div>
                <div>
                  <span>Order</span>
                  <strong>{upiPaymentRequest.orderId}</strong>
                </div>
              </div>
              <form className="form-grid" onSubmit={handleUpiPaymentConfirm}>
                <label className="full-span">
                  UPI transaction / reference id
                  <input
                    value={upiReference}
                    onChange={(event) => setUpiReference(event.target.value)}
                    placeholder="Example: 426912345678"
                    required
                  />
                </label>
                <button className="primary-action full-span" type="submit">I paid Rs.1</button>
                <button className="ghost-action full-span" type="button" onClick={handleUpiPaymentCancel}>
                  Cancel payment
                </button>
              </form>
            </div>
          </div>
          <div className="inline-note">
            Demo note: this app stores payment success after you confirm the UPI reference id. The Open UPI app link carries the Rs.1 amount; real bank settlement verification needs a PSP/gateway webhook.
          </div>
        </section>
      </div>
    );
  }

  if (!session) {
    return (
      <>
        <div className="auth-layout">
          <section className="auth-hero">
          <p className="brand-mark">FitTrack Pro Dashboard</p>
          <h1>Health tracking that feels organized, guided, and real.</h1>
          <p>
            Enter your details to create a private dashboard for food, calories, BMI, and trainer updates.
          </p>
          {hasStartedAuthDetails && (
            <div className="hero-points">
              <HeroPoint title="Daily dashboard" text="Calories consumed, calories burned, protein, and BMI in one home view." />
              <HeroPoint title="Trainer linking" text="Users can register under a trainer code or continue independently." />
              <HeroPoint title="Smarter logging" text="Food lookup and guided forms reduce manual entry." />
            </div>
          )}
          </section>

          <section className="auth-panel">
          <div className="auth-toggle">
            <button className={authMode === "login" ? "active" : ""} onClick={() => switchAuthMode("login")}>Login</button>
            <button className={authMode === "register" ? "active" : ""} onClick={() => switchAuthMode("register")}>Register</button>
          </div>

          {authMode === "login" && showForgotPassword && (
            <div className="content-stack">
              <form className="form-grid" onSubmit={handleForgotPassword}>
                <label className="full-span">
                  Email for reset code
                  <input
                    type="email"
                    value={forgotPasswordForm.email}
                    onChange={(event) => setForgotPasswordForm({ ...forgotPasswordForm, email: event.target.value })}
                    required
                  />
                </label>
                <button className="ghost-action full-span" type="submit">Send reset code</button>
              </form>

              <form className="form-grid" onSubmit={handleResetPassword}>
                <label>
                  Reset code
                  <input
                    value={forgotPasswordForm.resetCode}
                    onChange={(event) => setForgotPasswordForm({ ...forgotPasswordForm, resetCode: event.target.value.toUpperCase() })}
                    required
                  />
                </label>
                <label>
                  New password
                  <input
                    type="password"
                    value={forgotPasswordForm.newPassword}
                    onChange={(event) => setForgotPasswordForm({ ...forgotPasswordForm, newPassword: event.target.value })}
                    required
                  />
                </label>
                <button className="primary-action full-span" type="submit">Reset password</button>
              </form>
            </div>
          )}

          <form className="form-grid" onSubmit={handleAuthSubmit}>
            {authMode === "register" && (
              <>
                <label>
                  Name
                  <input value={authForm.name} onChange={(event) => setAuthForm({ ...authForm, name: event.target.value })} required />
                </label>
                <label>
                  Role
                  <select
                    value={authForm.role}
                    onChange={(event) =>
                      setAuthForm({
                        ...authForm,
                        role: event.target.value,
                        personalUse: event.target.value === "USER",
                        trainerCode: "",
                        gymCode: ""
                      })
                    }
                  >
                    <option value="USER">User</option>
                    <option value="TRAINER">Trainer</option>
                  </select>
                </label>
                {authForm.role === "USER" && (
                  <>
                    <label>
                      Account mode
                      <select
                        value={authForm.personalUse ? "SELF" : "TRAINER"}
                        onChange={(event) =>
                          setAuthForm({
                            ...authForm,
                            personalUse: event.target.value === "SELF",
                            trainerCode: event.target.value === "SELF" ? "" : authForm.trainerCode,
                            gymCode: event.target.value === "SELF" ? "" : authForm.gymCode
                          })
                        }
                      >
                        <option value="SELF">Personal use / no trainer</option>
                        <option value="TRAINER">Join under a trainer</option>
                      </select>
                    </label>
                    {!authForm.personalUse && (
                      <>
                        <label>
                          Gym
                          <select
                            value={authForm.gymCode}
                            onChange={(event) => setAuthForm({ ...authForm, gymCode: event.target.value, trainerCode: "" })}
                            required
                          >
                            <option value="">Select gym</option>
                            {gymOptions.map((gym) => (
                              <option key={gym.gymCode} value={gym.gymCode}>
                                {gym.gymName} - {gym.gymCode}
                              </option>
                            ))}
                          </select>
                        </label>
                        <label>
                          Trainer
                          <select
                            value={authForm.trainerCode}
                            onChange={(event) => setAuthForm({ ...authForm, trainerCode: event.target.value })}
                            required
                            disabled={!authForm.gymCode}
                          >
                            <option value="">{authForm.gymCode ? "Select trainer" : "Select gym first"}</option>
                            {filteredTrainerOptions.map((trainer) => (
                              <option key={trainer.id} value={trainer.trainerCode}>
                                {trainer.name} - {trainer.specialization || "General Fitness"} - {trainer.experienceYears || 0} yrs - {trainer.rating || 4.5} rating
                              </option>
                            ))}
                            {authForm.gymCode && filteredTrainerOptions.length === 0 && (
                              <option value="" disabled>No trainers in selected gym</option>
                            )}
                          </select>
                        </label>
                        <label>
                          Membership plan
                          <select
                            value={authForm.membershipPlanId}
                            onChange={(event) => setAuthForm({ ...authForm, membershipPlanId: event.target.value })}
                            required
                          >
                            <option value="">Select plan</option>
                            {membershipPlans.map((plan) => (
                              <option key={plan.id} value={plan.id}>
                                {plan.name} - Rs.{formatNumber(membershipDisplayPrices[String(plan.name || "").trim().toLowerCase()] || plan.amount || 1)} membership - {plan.durationMonths} month(s)
                              </option>
                            ))}
                          </select>
                        </label>
                        <div className="desktop-form-spacer" aria-hidden="true" />
                      </>
                    )}
                    <label>
                      Age
                      <input
                        value={authForm.age}
                        onChange={(event) => setAuthForm({ ...authForm, age: event.target.value })}
                      />
                    </label>
                    <label>
                      Height (cm)
                      <input
                        value={authForm.height}
                        onChange={(event) => setAuthForm({ ...authForm, height: event.target.value })}
                        placeholder="Example: 170"
                      />
                    </label>
                    <label>
                      Weight (kg)
                      <input
                        value={authForm.weight}
                        onChange={(event) => setAuthForm({ ...authForm, weight: event.target.value })}
                      />
                    </label>
                    <label>
                      Fitness goal
                      <input
                        value={authForm.fitnessGoal}
                        onChange={(event) => setAuthForm({ ...authForm, fitnessGoal: event.target.value })}
                      />
                    </label>
                  </>
                )}
                {authForm.role === "TRAINER" && (
                  <>
                    <label>
                      Gym
                      <select
                        value={authForm.gymCode}
                        onChange={(event) => setAuthForm({ ...authForm, gymCode: event.target.value })}
                        required
                      >
                        <option value="">Select gym</option>
                        {gymOptions.map((gym) => (
                          <option key={gym.gymCode} value={gym.gymCode}>
                            {gym.gymName} - {gym.gymCode}
                          </option>
                        ))}
                      </select>
                    </label>
                    <label>
                      Experience years
                      <input value={authForm.experienceYears} onChange={(event) => setAuthForm({ ...authForm, experienceYears: event.target.value })} />
                    </label>
                    <label>
                      Specialization
                      <input value={authForm.specialization} onChange={(event) => setAuthForm({ ...authForm, specialization: event.target.value })} />
                    </label>
                    <label>
                      Rating
                      <input value={authForm.rating} onChange={(event) => setAuthForm({ ...authForm, rating: event.target.value })} placeholder="4.5" />
                    </label>
                  </>
                )}
              </>
            )}

            <label>
              Email
              <input type="email" value={authForm.email} onChange={(event) => setAuthForm({ ...authForm, email: event.target.value })} required />
            </label>

            <label>
              Password
              <input type="password" value={authForm.password} onChange={(event) => setAuthForm({ ...authForm, password: event.target.value })} required />
            </label>

            {authMode === "register" && (
              <div className={`password-policy full-span ${passwordMeetsPolicy ? "valid" : ""}`}>
                Password must include one uppercase letter, one number, and one special character.
              </div>
            )}

            <button className="primary-action full-span" type="submit" disabled={loading}>
              {loading ? "Please wait..." : authMode === "login" ? "Login to dashboard" : "Create account"}
            </button>
          </form>

          {authMode === "login" && (
            <button className="ghost-action full-span" type="button" onClick={() => setShowForgotPassword((current) => !current)}>
              {showForgotPassword ? "Hide password recovery" : "Forgot password"}
            </button>
          )}

          <div className="inline-note">
            Need help? Use the support section after login or email <strong>jayasaideepika8@gmail.com</strong>.
          </div>

          {shouldShowStatus() && <StatusBanner status={status} />}
          </section>
        </div>
        {renderUpiPaymentModal()}
      </>
    );
  }

  if (trainerApprovalPending) {
    return (
      <div className="auth-layout approval-layout">
        <section className="auth-hero">
          <p className="brand-mark">FitTrack Pro Trainer</p>
          <h1>Your trainer account is waiting for admin approval.</h1>
          <p>
            You can use these credentials again later. This screen will stay here until an admin approves your trainer account.
          </p>
          <div className="hero-points">
            <HeroPoint title="Account received" text="Your registration details and selected gym are saved." />
            <HeroPoint title="Admin review" text="An admin must approve trainer access before the dashboard opens." />
            <HeroPoint title="After approval" text="Login will take you to the trainer home page with member selection and dashboard views." />
          </div>
        </section>

        <section className="auth-panel approval-panel">
          <div className="content-stack">
            <div className="info-strip stacked">
              <div>
                <span>Name</span>
                <strong>{session.name}</strong>
              </div>
              <div>
                <span>Email</span>
                <strong>{session.email}</strong>
              </div>
              <div>
                <span>Gym</span>
                <strong>{session.gymName || session.gymCode || "Selected gym"}</strong>
              </div>
              <div>
                <span>Status</span>
                <strong>Pending admin approval</strong>
              </div>
            </div>
            <div className="inline-note">
              Need help? Email <strong>jayasaideepika8@gmail.com</strong>.
            </div>
            {shouldShowStatus() && <StatusBanner status={status} />}
            <button className="ghost-action full-span" type="button" onClick={logout}>
              Logout
            </button>
          </div>
        </section>
      </div>
    );
  }

  return (
    <div className="workspace-shell">
      <aside className="sidebar">
        <div className="sidebar-top">
          <div className="logo-chip">FP</div>
          <div>
            <p className="sidebar-label">FitTrack Pro</p>
            <h2>{session.role === "ADMIN" ? "Admin Console" : session.role === "TRAINER" ? "Trainer Console" : "User Console"}</h2>
          </div>
        </div>

        <nav className="sidebar-nav">
          {navigationItems.map((item) => (
            <button
              key={item.key}
              className={`nav-item ${currentSection === item.key ? "active" : ""}`}
              onClick={() => setCurrentSection(item.key)}
            >
              {item.label}
            </button>
          ))}
        </nav>

        <div className="sidebar-meta">
          <p><strong>{session.name}</strong></p>
          <p>{session.email}</p>
          {session.role === "TRAINER" && <p>Trainer code: <strong>{session.trainerCode || "Generating..."}</strong></p>}
          {session.role === "TRAINER" && <p>Gym: <strong>{session.gymName || session.gymCode || "Not linked"}</strong></p>}
          {session.role !== "ADMIN" && (profile?.personalUse ? (
            <p>Mode: Personal use</p>
          ) : (
            <p>Trainer link: {profile?.assignedTrainerName || profile?.assignedTrainerCode || "Assigned"}</p>
          ))}
        </div>
      </aside>

      <main className="content-shell">
        <header className="content-header">
          <div>
            <p className="brand-mark">Dashboard</p>
            <h1>{sectionTitle(currentSection)}</h1>
            <p className="header-copy">
              {session.role === "ADMIN"
                ? "Manage FitTrack Pro users and trainers."
                : session.role === "TRAINER"
                ? `Viewing ${viewedUser ? viewedUser.name : "member"} for ${selectedDate}.`
                : "Track your day, update your profile, and keep progress synced."}
            </p>
          </div>

          <div className="header-actions">
            {session.role !== "ADMIN" && (
              <label>
                Focus date
                <input type="date" value={selectedDate} onChange={(event) => setSelectedDate(event.target.value)} />
              </label>
            )}
            {session.role === "TRAINER" && (
              <label>
                Member
                <select value={viewedUserId} onChange={(event) => setViewedUserId(event.target.value)}>
                  {users.length === 0 && <option value={session.id}>No assigned users yet</option>}
                  {users.map((user) => (
                    <option key={user.id} value={user.id}>
                      {user.name} (#{user.id}){user.gymName ? ` - ${user.gymName}` : ""}
                    </option>
                  ))}
                </select>
              </label>
            )}
            <button className="ghost-action" onClick={logout}>Logout</button>
          </div>
        </header>

        {shouldShowStatus() && <StatusBanner status={status} />}
        {loading && <div className="inline-note">Refreshing latest data...</div>}

        {currentSection === "home" && (
          <HomeSection
            dailyAnalytics={dailyAnalytics}
            profile={profile}
            weeklyProgress={weeklyProgress}
            session={session}
            viewedUser={viewedUser}
            workouts={workouts}
          />
        )}

        {currentSection === "admin" && session.role === "ADMIN" && (
          <div className="content-stack">
            <SectionPanel title="Admin gym registry" subtitle="Register, update, and remove gyms used by trainer signup">
              <form className="form-grid" onSubmit={handleAdminGymSave}>
                <label>
                  Gym name
                  <input value={adminGymForm.gymName} onChange={(event) => setAdminGymForm({ ...adminGymForm, gymName: event.target.value })} required />
                </label>
                <label>
                  Gym code
                  <input
                    value={adminGymForm.gymCode}
                    onChange={(event) => setAdminGymForm({ ...adminGymForm, gymCode: event.target.value.toUpperCase() })}
                    disabled={Boolean(adminGymForm.lockedCode)}
                    required
                  />
                </label>
                <label>
                  Address
                  <input value={adminGymForm.address || ""} onChange={(event) => setAdminGymForm({ ...adminGymForm, address: event.target.value })} />
                </label>
                <label>
                  Contact
                  <input value={adminGymForm.contact || ""} onChange={(event) => setAdminGymForm({ ...adminGymForm, contact: event.target.value })} />
                </label>
                <label className="full-span">
                  Facilities
                  <input value={adminGymForm.facilities || ""} onChange={(event) => setAdminGymForm({ ...adminGymForm, facilities: event.target.value })} />
                </label>
                <label className="full-span">
                  Description
                  <input value={adminGymForm.description || ""} onChange={(event) => setAdminGymForm({ ...adminGymForm, description: event.target.value })} />
                </label>
                <label>
                  Active
                  <select value={adminGymForm.active === false ? "false" : "true"} onChange={(event) => setAdminGymForm({ ...adminGymForm, active: event.target.value === "true" })}>
                    <option value="true">Enabled</option>
                    <option value="false">Disabled</option>
                  </select>
                </label>
                <button className="primary-action full-span" type="submit">
                  {adminGymForm.lockedCode ? "Update gym" : "Register gym"}
                </button>
                {adminGymForm.lockedCode && (
                  <button className="ghost-action full-span" type="button" onClick={() => setAdminGymForm(emptyAdminGymForm)}>
                    Cancel gym edit
                  </button>
                )}
              </form>
              <div className="list-stack compact admin-list-space">
                {adminGyms.map((gym) => (
                  <article key={gym.gymCode} className="list-card">
                    <div>
                      <h3>{gym.gymName}</h3>
                      <p>{gym.gymCode} - {gym.active === false ? "Disabled" : "Active"}</p>
                      {gym.address && <p>{gym.address}</p>}
                      {gym.facilities && <p>{gym.facilities}</p>}
                    </div>
                    <div className="list-meta">
                      <button className="inline-action" type="button" onClick={() => setAdminGymForm({ ...gym, lockedCode: gym.gymCode })}>
                        Edit
                      </button>
                      <button className="inline-action danger" type="button" onClick={() => handleAdminGymDelete(gym.gymCode)}>
                        Delete
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>

            <SectionPanel title="Membership plans" subtitle="Create, update, enable, disable, and remove gym membership plans">
              <form className="form-grid" onSubmit={handleMembershipPlanSave}>
                <label>
                  Plan name
                  <input value={membershipPlanForm.name} onChange={(event) => setMembershipPlanForm({ ...membershipPlanForm, name: event.target.value })} required />
                </label>
                <label>
                  Demo amount (Rs.)
                  <input type="number" min="1" max="1" value="1" disabled required />
                </label>
                <label>
                  Duration months
                  <input type="number" min="1" value={membershipPlanForm.durationMonths} onChange={(event) => setMembershipPlanForm({ ...membershipPlanForm, durationMonths: event.target.value })} required />
                </label>
                <label>
                  Status
                  <select value={membershipPlanForm.active === false ? "false" : "true"} onChange={(event) => setMembershipPlanForm({ ...membershipPlanForm, active: event.target.value === "true" })}>
                    <option value="true">Enabled</option>
                    <option value="false">Disabled</option>
                  </select>
                </label>
                <button className="primary-action full-span" type="submit">
                  {membershipPlanForm.id ? "Update plan" : "Create plan"}
                </button>
                {membershipPlanForm.id && (
                  <button className="ghost-action full-span" type="button" onClick={() => setMembershipPlanForm(emptyMembershipPlanForm)}>
                    Cancel plan edit
                  </button>
                )}
              </form>
              <div className="list-stack compact admin-list-space">
                {adminMembershipPlans.map((plan) => (
                  <article key={plan.id} className="list-card">
                    <div>
                      <h3>{plan.name}</h3>
                      <p>Rs.1 demo - {plan.durationMonths} month(s) - {plan.active ? "Enabled" : "Disabled"}</p>
                      <p>{plan.benefits || membershipBenefits(plan)}</p>
                    </div>
                    <div className="list-meta">
                      <button className="inline-action" type="button" onClick={() => setMembershipPlanForm(plan)}>
                        Edit
                      </button>
                      <button className="inline-action danger" type="button" onClick={() => handleMembershipPlanDelete(plan.id)}>
                        Delete
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>

            <SectionPanel title="Admin account management" subtitle="Add, update, and remove FitTrack Pro users and trainers">
              <form className="form-grid" onSubmit={handleAdminAccountSave}>
                <label>
                  Name
                  <input value={adminAccountForm.name} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, name: event.target.value })} required />
                </label>
                <label>
                  Email
                  <input type="email" value={adminAccountForm.email} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, email: event.target.value })} required />
                </label>
                <label>
                  Role
                  <select value={adminAccountForm.role} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, role: event.target.value, gymCode: "" })}>
                    <option value="USER">User</option>
                    <option value="TRAINER">Trainer</option>
                  </select>
                </label>
                {adminAccountForm.role === "TRAINER" && (
                  <>
                    <label>
                      Gym
                      <select value={adminAccountForm.gymCode || ""} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, gymCode: event.target.value })} required>
                        <option value="">Select gym</option>
                        {adminGyms.map((gym) => (
                          <option key={gym.gymCode} value={gym.gymCode}>
                            {gym.gymName} - {gym.gymCode}
                          </option>
                        ))}
                      </select>
                    </label>
                    <label>
                      Experience years
                      <input value={adminAccountForm.experienceYears || ""} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, experienceYears: event.target.value })} />
                    </label>
                    <label>
                      Specialization
                      <input value={adminAccountForm.specialization || ""} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, specialization: event.target.value })} />
                    </label>
                    <label>
                      Rating
                      <input value={adminAccountForm.rating || ""} onChange={(event) => setAdminAccountForm({ ...adminAccountForm, rating: event.target.value })} />
                    </label>
                    <label className="checkbox-label">
                      <input
                        type="checkbox"
                        checked={adminAccountForm.trainerApproved !== false}
                        onChange={(event) => setAdminAccountForm({ ...adminAccountForm, trainerApproved: event.target.checked })}
                      />
                      Approved trainer
                    </label>
                  </>
                )}
                <label>
                  Password
                  <input
                    type="password"
                    value={adminAccountForm.password}
                    onChange={(event) => setAdminAccountForm({ ...adminAccountForm, password: event.target.value })}
                    placeholder={adminAccountForm.id ? "Leave blank to keep current" : "Required for new account"}
                    required={!adminAccountForm.id}
                  />
                </label>
                <button className="primary-action full-span" type="submit">
                  {adminAccountForm.id ? "Update account" : "Add account"}
                </button>
                {adminAccountForm.id && (
                  <button className="ghost-action full-span" type="button" onClick={() => setAdminAccountForm(emptyAdminAccountForm)}>
                    Cancel edit
                  </button>
                )}
              </form>
            </SectionPanel>

            <SectionPanel title="Users and trainers" subtitle="Current registered accounts">
              <div className="list-stack">
                {adminAccounts.map((account) => (
                  <article key={account.id} className="list-card">
                    <div>
                      <h3>{account.name}</h3>
                      <p>{account.email}</p>
                      {account.trainerCode && <p>Trainer code: {account.trainerCode}</p>}
                      {account.gymName && <p>Gym: {account.gymName} ({account.gymCode})</p>}
                      {account.specialization && <p>{account.specialization} - {account.experienceYears || 0} yrs - {account.rating || 4.5} rating</p>}
                      {account.role === "TRAINER" && (
                        <p>Status: {account.trainerApproved === false ? "Pending admin approval" : "Approved"}</p>
                      )}
                    </div>
                    <div className="list-meta">
                      <span>{account.role}</span>
                      {account.role === "TRAINER" && account.trainerApproved === false && (
                        <button className="inline-action" type="button" onClick={() => handleApproveTrainer(account.id)}>
                          Approve
                        </button>
                      )}
                      <button className="inline-action" type="button" onClick={() => setAdminAccountForm({
                        id: account.id,
                        name: account.name,
                        email: account.email,
                        password: "",
                        role: account.role,
                        gymCode: account.gymCode || "",
                        experienceYears: account.experienceYears || "",
                        specialization: account.specialization || "",
                        rating: account.rating || "",
                        trainerApproved: account.trainerApproved !== false
                      })}>
                        Edit
                      </button>
                      <button className="inline-action danger" type="button" onClick={() => handleAdminAccountDelete(account.id)}>
                        Delete
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>

            <SectionPanel title="Support queries" subtitle="Requests submitted from user, trainer, and admin support forms">
              <div className="list-stack">
                {supportQueries.length === 0 && <div className="empty-state">No support queries have been submitted yet.</div>}
                {supportQueries.map((query) => (
                  <article key={query.id} className="list-card">
                    <div>
                      <h3>{query.subject}</h3>
                      <p>{query.message}</p>
                      <p>{query.name} - {query.email}</p>
                      <p>Created: {String(query.createdAt || "").replace("T", " ").slice(0, 16)}</p>
                    </div>
                    <div className="list-meta">
                      <span>{query.status}</span>
                      {query.status !== "RESOLVED" && (
                        <button className="inline-action" type="button" onClick={() => handleSupportQueryResolve(query.id)}>
                          Resolve
                        </button>
                      )}
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>
          </div>
        )}

        {currentSection === "profile" && (
          <SectionPanel title="Profile details" subtitle="Update body metrics, BMI inputs, and account context">
            <form className="form-grid" onSubmit={handleProfileUpdate}>
              <div className="full-span">
                {!isEditingProfile ? (
                  <button className="ghost-action" type="button" onClick={() => setIsEditingProfile(true)}>Edit profile</button>
                ) : (
                  <button className="ghost-action" type="button" onClick={() => setIsEditingProfile(false)}>Cancel edit</button>
                )}
              </div>
              <label>
                Name
                <input disabled={!isEditingProfile} value={profileForm.name} onChange={(event) => setProfileForm({ ...profileForm, name: event.target.value })} />
              </label>
              <label>
                Email
                <input disabled={!isEditingProfile} type="email" value={profileForm.email} onChange={(event) => setProfileForm({ ...profileForm, email: event.target.value })} />
              </label>
              <label>
                Age
                <input disabled={!isEditingProfile} value={profileForm.age} onChange={(event) => setProfileForm({ ...profileForm, age: event.target.value })} />
              </label>
              <label>
                Height (cm)
                <input disabled={!isEditingProfile} value={profileForm.height} onChange={(event) => setProfileForm({ ...profileForm, height: event.target.value })} />
              </label>
              <label>
                Weight (kg)
                <input disabled={!isEditingProfile} value={profileForm.weight} onChange={(event) => setProfileForm({ ...profileForm, weight: event.target.value })} />
              </label>
              {session.role !== "TRAINER" && (
                <label>
                  Fitness goal
                  <input disabled={!isEditingProfile} value={profileForm.fitnessGoal} onChange={(event) => setProfileForm({ ...profileForm, fitnessGoal: event.target.value })} />
                </label>
              )}
              <div className="info-strip full-span">
                <div>
                  <span>Assigned trainer</span>
                  <strong>{profile?.personalUse ? "Personal use account" : profile?.assignedTrainerName || profile?.assignedTrainerCode || "No trainer linked"}</strong>
                </div>
                <div>
                  <span>Gym</span>
                  <strong>{profile?.gymName ? `${profile.gymName} (${profile.gymCode})` : "No gym linked"}</strong>
                </div>
                <div>
                  <span>BMI</span>
                  <strong>{profile?.bmi ? `${profile.bmi.toFixed(2)} (${profile.bmiCategory})` : "Add height and weight"}</strong>
                </div>
              </div>
              {isEditingProfile && <button className="primary-action full-span" type="submit">Save details</button>}
            </form>
          </SectionPanel>
        )}

        {currentSection === "membership" && session.role === "USER" && (
          <div className="content-stack">
            <SectionPanel title="Membership" subtitle="Personal users have free access; gym members can activate or renew a plan">
              <div className="info-strip stacked">
                <div>
                  <span>Account type</span>
                  <strong>{membershipStatus?.gymMember ? "Gym member" : "Personal Fitness"}</strong>
                </div>
                <div>
                  <span>Status</span>
                  <strong>{membershipStatus?.status || "PERSONAL"}</strong>
                </div>
                <div>
                  <span>Membership</span>
                  <strong>{membershipStatus?.membershipPlanName || "No paid plan"}</strong>
                </div>
                <div>
                  <span>Expiry date</span>
                  <strong>{membershipStatus?.expiryDate || "Not applicable"}</strong>
                </div>
              </div>
            </SectionPanel>
            <SectionPanel title={membershipStatus?.active === false ? "Renew membership" : "Membership plans"} subtitle="Choose a plan and complete the Rs.1 UPI demo payment">
              <div className="list-stack compact">
                {membershipPlans.map((plan) => (
                  <article key={plan.id} className="list-card">
                    <div>
                      <h3>{plan.name}</h3>
                      <p>Rs.1 demo payment for {plan.durationMonths} month(s)</p>
                      <p>{plan.benefits || membershipBenefits(plan)}</p>
                    </div>
                    <div className="list-meta">
                      <button className="inline-action" type="button" onClick={() => handleMembershipRenew(plan.id)}>
                        {membershipStatus?.active === false ? "Renew" : "Activate"}
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>
          </div>
        )}

        {currentSection === "workouts" && (
          <div className="content-stack">
            {session.role === "TRAINER" && (
              <SectionPanel title="Assign workout" subtitle="Choose a linked user, then add the workout details">
                <form className="form-grid" onSubmit={handleWorkoutPlan}>
                  <label>
                    User
                    <select
                      value={workoutPlanForm.userId}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, userId: event.target.value })}
                      required
                    >
                      <option value="">Select user</option>
                      {users.map((user) => (
                        <option key={user.id} value={user.id}>{user.name} (#{user.id})</option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Workout
                    <select
                      value={workoutPlanForm.workoutName}
                      onChange={(event) => applyWorkoutSelection(event.target.value)}
                      required
                    >
                      <option value="">Select workout</option>
                      {workoutCatalog.map((workout) => (
                        <option key={workout.workoutName} value={workout.workoutName}>
                          {workout.workoutName} - {workout.category} - {workout.difficulty}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Assignment date
                    <input
                      type="date"
                      value={workoutPlanForm.assignedDate}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, assignedDate: event.target.value })}
                      required
                    />
                  </label>
                  <label className="full-span">
                    Description
                    <input
                      value={workoutPlanForm.description}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, description: event.target.value })}
                      placeholder="Optional notes for this workout"
                    />
                  </label>
                  <label>
                    Duration (minutes)
                    <input
                      value={workoutPlanForm.duration}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, duration: event.target.value })}
                      placeholder="30"
                    />
                  </label>
                  <label>
                    Difficulty
                    <select value={workoutPlanForm.difficulty} onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, difficulty: event.target.value })}>
                      <option value="BEGINNER">Beginner</option>
                      <option value="INTERMEDIATE">Intermediate</option>
                      <option value="ADVANCED">Advanced</option>
                    </select>
                  </label>
                  <div className="info-strip full-span">
                    <div>
                      <span>Category</span>
                      <strong>{workoutPlanForm.category || "--"}</strong>
                    </div>
                    <div>
                      <span>Suggested sets / duration</span>
                      <strong>{workoutPlanForm.mainMuscleTarget || "--"}</strong>
                    </div>
                    <div>
                      <span>Equipment</span>
                      <strong>{workoutPlanForm.equipmentNeeded || "--"}</strong>
                    </div>
                    <div>
                      <span>Calories burned</span>
                      <strong>{formatNumber(workoutPlanForm.estimatedCaloriesBurned)}</strong>
                    </div>
                  </div>
                  <button className="primary-action full-span" type="submit">Assign workout</button>
                </form>
              </SectionPanel>
            )}

            {session.role === "USER" && isOwnDashboard && (
              <SectionPanel title="Log your workout" subtitle="Choose a workout from the catalog and save it for today">
                <form className="form-grid" onSubmit={handleSelfWorkoutLog}>
                  <label>
                    Workout
                    <select
                      value={workoutPlanForm.workoutName}
                      onChange={(event) => applyWorkoutSelection(event.target.value)}
                      required
                    >
                      <option value="">Select workout</option>
                      {workoutCatalog.map((workout) => (
                        <option key={workout.workoutName} value={workout.workoutName}>
                          {workout.workoutName} - {workout.category} - {workout.difficulty}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Date
                    <input
                      type="date"
                      value={workoutPlanForm.assignedDate}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, assignedDate: event.target.value })}
                      required
                    />
                  </label>
                  <label>
                    Duration (minutes)
                    <input
                      type="number"
                      min="1"
                      value={workoutPlanForm.duration}
                      onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, duration: event.target.value })}
                      placeholder="30"
                    />
                  </label>
                  <label>
                    Difficulty
                    <select value={workoutPlanForm.difficulty} onChange={(event) => setWorkoutPlanForm({ ...workoutPlanForm, difficulty: event.target.value })}>
                      <option value="BEGINNER">Beginner</option>
                      <option value="INTERMEDIATE">Intermediate</option>
                      <option value="ADVANCED">Advanced</option>
                    </select>
                  </label>
                  <div className="info-strip full-span">
                    <div>
                      <span>Category</span>
                      <strong>{workoutPlanForm.category || "--"}</strong>
                    </div>
                    <div>
                      <span>Suggested sets / duration</span>
                      <strong>{workoutPlanForm.mainMuscleTarget || "--"}</strong>
                    </div>
                    <div>
                      <span>Equipment</span>
                      <strong>{workoutPlanForm.equipmentNeeded || "--"}</strong>
                    </div>
                    <div>
                      <span>Calories burned</span>
                      <strong>{formatNumber(workoutPlanForm.estimatedCaloriesBurned)}</strong>
                    </div>
                  </div>
                  <button className="primary-action full-span" type="submit">Save workout log</button>
                </form>
              </SectionPanel>
            )}

            <SectionPanel title="Workout log" subtitle="Review assigned workouts and record completions">
              {workouts.length === 0 ? (
                <div className="empty-state">No workout plans are assigned yet.</div>
              ) : (
                <>
                  {session.role === "USER" && isOwnDashboard && (
                    <div className="access-panel">
                      <label>
                        Select assigned workout
                        <select value={selectedWorkoutId} onChange={(event) => setSelectedWorkoutId(event.target.value)}>
                          {workouts.map((workout) => (
                            <option key={workout.id} value={workout.id}>
                              {workout.workoutName} - {workout.duration} min - {workout.difficulty}
                            </option>
                          ))}
                        </select>
                      </label>
                      <button
                        className="primary-action"
                        type="button"
                        onClick={() => selectedWorkoutId && handleWorkoutComplete(Number(selectedWorkoutId))}
                      >
                        Mark selected complete
                      </button>
                    </div>
                  )}
                  <div className="list-stack">
                    {workouts.map((workout) => (
                      <article key={workout.id} className="list-card">
                        <div>
                          <h3>{workout.workoutName}</h3>
                          <p>{workout.description || "No description added."}</p>
                          <p>{workout.assignedDate ? `Assigned for ${workout.assignedDate}` : "No assigned date"}</p>
                        </div>
                        <div className="list-meta">
                          <span>{workout.duration} min</span>
                          <span>{workout.difficulty}</span>
                          {workout.estimatedCaloriesBurned && <span>{workout.estimatedCaloriesBurned} cal</span>}
                          {session.role === "USER" && isOwnDashboard && (
                            <button className="inline-action" onClick={() => handleWorkoutComplete(workout.id)} disabled={workout.completed}>
                              {workout.completed ? "Completed" : "Mark complete"}
                            </button>
                          )}
                        </div>
                      </article>
                    ))}
                  </div>
                </>
              )}
            </SectionPanel>
          </div>
        )}

        {currentSection === "diet" && (
          <div className="content-stack">
            {session.role === "TRAINER" ? (
              <SectionPanel title="Assign diet" subtitle="Choose a linked user, then add the food plan">
                <form className="form-grid" onSubmit={handleDietPlan}>
                  <label>
                    User
                    <select
                      value={dietPlanForm.userId}
                      onChange={(event) => setDietPlanForm({ ...dietPlanForm, userId: event.target.value })}
                      required
                    >
                      <option value="">Select user</option>
                      {users.map((user) => (
                        <option key={user.id} value={user.id}>{user.name} (#{user.id})</option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Diet item
                    <select
                      value={dietPlanForm.planName}
                      onChange={(event) => applyDietPlanSelection(event.target.value)}
                      required
                    >
                      <option value="">Select food</option>
                      {foodCatalog.map((food) => (
                        <option key={food.foodName} value={food.foodName}>
                          {food.foodName} - {food.quantityReference}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Assignment date
                    <input
                      type="date"
                      value={dietPlanForm.assignedDate}
                      onChange={(event) => setDietPlanForm({ ...dietPlanForm, assignedDate: event.target.value })}
                      required
                    />
                  </label>
                  <label className="full-span">
                    Description
                    <input
                      value={dietPlanForm.description}
                      onChange={(event) => setDietPlanForm({ ...dietPlanForm, description: event.target.value })}
                      placeholder="Optional meal notes"
                    />
                  </label>
                  <label>
                    Target calories
                    <input
                      type="number"
                      min="0"
                      value={dietPlanForm.targetCalories}
                      onChange={(event) => setDietPlanForm({ ...dietPlanForm, targetCalories: event.target.value })}
                      required
                    />
                  </label>
                  <button className="primary-action full-span" type="submit">Assign diet</button>
                </form>
              </SectionPanel>
            ) : (
              <SectionPanel title="Diet log" subtitle="Enter food and quantity only, then let nutrition values fill automatically">
                <form className="form-grid" onSubmit={handleDietLog}>
                  <label>
                    Food item
                    <select
                      value={dietForm.foodName}
                      onChange={(event) => applyFoodSelection(event.target.value)}
                      required
                    >
                      <option value="">Select food</option>
                      {foodCatalog.map((food) => (
                        <option key={food.foodName} value={food.foodName}>
                          {food.foodName} - {food.servingUnit}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Quantity
                    <input
                      value={dietForm.quantity}
                      onChange={(event) => setDietForm({ ...dietForm, quantity: event.target.value })}
                      placeholder="Example: 150"
                    />
                  </label>
                  <label>
                    Date
                    <input type="date" value={dietForm.date} onChange={(event) => setDietForm({ ...dietForm, date: event.target.value })} />
                  </label>
                  <div className="full-span">
                    <button className="ghost-action" type="button" onClick={() => lookupNutrition()}>
                      Lookup nutrition
                    </button>
                  </div>
                  <div className="info-strip full-span">
                    <div>
                      <span>Category</span>
                      <strong>{dietLookup?.category || "--"}</strong>
                    </div>
                    <div>
                      <span>Calories / unit</span>
                      <strong>{formatNumber(dietLookup?.caloriesPerUnit)}</strong>
                    </div>
                    <div>
                      <span>Protein / unit</span>
                      <strong>{dietLookup?.proteinPerUnit ? `${dietLookup.proteinPerUnit.toFixed(3)} g` : "--"}</strong>
                    </div>
                    <div>
                      <span>Carbs / unit</span>
                      <strong>{dietLookup?.carbsPerUnit ? `${dietLookup.carbsPerUnit.toFixed(3)} g` : "--"}</strong>
                    </div>
                    <div>
                      <span>Fat / unit</span>
                      <strong>{dietLookup?.fatPerUnit ? `${dietLookup.fatPerUnit.toFixed(3)} g` : "--"}</strong>
                    </div>
                    <div>
                      <span>Fiber / unit</span>
                      <strong>{dietLookup?.fiberPerUnit ? `${dietLookup.fiberPerUnit.toFixed(3)} g` : "--"}</strong>
                    </div>
                    <div>
                      <span>Quantity guidance</span>
                      <strong>{dietLookup?.quantityHint || "Lookup a food item to see the expected unit."}</strong>
                    </div>
                    <div>
                      <span>Reference</span>
                      <strong>{dietLookup?.quantityReference || "--"}</strong>
                    </div>
                  </div>
                  <button className="primary-action full-span" type="submit">Save diet log</button>
                </form>
              </SectionPanel>
            )}

            <SectionPanel title="Assigned diet plans" subtitle="Diet assignments for the selected member">
              {dietPlans.length === 0 ? (
                <div className="empty-state">No diet plans are assigned yet.</div>
              ) : (
                <div className="list-stack">
                  {dietPlans.map((plan) => (
                    <article key={plan.id} className="list-card">
                      <div>
                        <h3>{plan.planName}</h3>
                        <p>{plan.description || "No description added."}</p>
                        <p>{plan.assignedDate ? `Assigned for ${plan.assignedDate}` : "No assigned date"}</p>
                      </div>
                      <div className="list-meta">
                        <span>{formatNumber(plan.targetCalories)} cal target</span>
                        {session.role === "USER" && isOwnDashboard && (
                          completedDietPlanIds.has(plan.id) ? (
                            <span>Completed</span>
                          ) : (
                            <button className="inline-action" onClick={() => handleDietPlanComplete(plan.id)}>
                              Mark complete
                            </button>
                          )
                        )}
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </SectionPanel>
          </div>
        )}

        {currentSection === "notifications" && (
          <SectionPanel title="Notifications" subtitle={`Unread updates for ${selectedDate}`}>
            {notificationUnavailable ? (
              <div className="inline-note warning">Notifications could not be loaded. Make sure the API gateway is on port 8080 and notification-service is on port 8087, then refresh this page.</div>
            ) : notifications.filter((notification) => !notification.read && notificationDate(notification) === selectedDate).length === 0 ? (
              <div className="empty-state">No unread notifications for this day.</div>
            ) : (
              <div className="list-stack">
                {notifications
                  .filter((notification) => !notification.read && notificationDate(notification) === selectedDate)
                  .map((notification) => (
                  <article
                    key={notification.id}
                    className={`notification-card ${notification.read ? "read" : "unread"}`}
                  >
                    <div>
                      <h3>{notification.title}</h3>
                      <p>{notification.message}</p>
                    </div>
                    <div className="list-meta">
                      <span>{notification.type}</span>
                      <button className="inline-action" type="button" onClick={() => markNotificationRead(notification.id)}>
                        Mark as read
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </SectionPanel>
        )}

        {currentSection === "support" && (
          <SectionPanel title="Support" subtitle="Send your issue to jayasaideepika8@gmail.com and expect a reply within 2 business days">
            <form className="form-grid" onSubmit={handleSupportEmail}>
              <label>
                Name
                <input value={supportForm.name} onChange={(event) => setSupportForm({ ...supportForm, name: event.target.value })} required />
              </label>
              <label>
                Email
                <input type="email" value={supportForm.email} onChange={(event) => setSupportForm({ ...supportForm, email: event.target.value })} required />
              </label>
              <label className="full-span">
                Subject
                <input value={supportForm.subject} onChange={(event) => setSupportForm({ ...supportForm, subject: event.target.value })} required />
              </label>
              <label className="full-span">
                Issue details
                <textarea rows="6" value={supportForm.message} onChange={(event) => setSupportForm({ ...supportForm, message: event.target.value })} required />
              </label>
              <button className="primary-action full-span" type="submit">Send support email</button>
            </form>
          </SectionPanel>
        )}

        {currentSection === "trainer-center" && session.role === "TRAINER" && (
          <div className="content-stack">
            <SectionPanel title="Trainer details" subtitle="Share your trainer code so users can link themselves during registration">
              <div className="info-strip stacked">
                <div>
                  <span>Trainer code</span>
                  <strong>{session.trainerCode || "Generated on first login"}</strong>
                </div>
                <div>
                  <span>Assigned members</span>
                  <strong>{users.length}</strong>
                </div>
              </div>
              <div className="list-stack compact">
                {users.length === 0 && <div className="empty-state">No users are linked to your trainer code yet.</div>}
                {users.map((user) => (
                  <article key={user.id} className="list-card">
                    <div>
                      <h3>{user.name}</h3>
                      <p>{user.email}</p>
                      <p>
                        Gym: {user.gymName ? `${user.gymName}${user.gymCode ? ` (${user.gymCode})` : ""}` : "Not linked"}
                      </p>
                      <p>
                        Trainer: {user.assignedTrainerName || user.assignedTrainerCode || session.name}
                        {user.assignedTrainerCode ? ` (${user.assignedTrainerCode})` : ""}
                      </p>
                    </div>
                    <div className="list-meta">
                      <span>#{user.id}</span>
                      <span>{user.personalUse ? "Personal use" : "Assigned"}</span>
                    </div>
                  </article>
                ))}
              </div>
            </SectionPanel>
          </div>
        )}
      </main>
      {renderUpiPaymentModal()}
    </div>
  );
}

function HomeSection({ dailyAnalytics, profile, weeklyProgress, session, viewedUser, workouts }) {
  const chartData = buildWeeklyChartData(weeklyProgress);
  const distributionData = buildWorkoutDistribution(workouts);
  const recentActivities = workouts.slice(0, 6).map((workout) => ({
    workout: workout.workoutName,
    calories: workout.estimatedCaloriesBurned || 0,
    date: workout.assignedDate || "--",
    status: Number(dailyAnalytics?.workoutsCompleted || 0) > 0 ? "Completed" : "Pending"
  }));
  const completionTotal = chartData.reduce((total, item) => total + Number(item.workoutsCompleted || 0), 0);
  const weeklyCaloriesBurned = chartData.reduce((total, item) => total + Number(item.caloriesBurned || 0), 0);

  return (
    <div className="content-stack">
      <SectionPanel
        title="Today at a glance"
        subtitle={
          session.role === "TRAINER"
            ? `Daily dashboard for ${viewedUser?.name || "selected member"}`
            : "Calories, protein, and BMI for the selected day"
        }
      >
        <div className="home-metrics">
          <MetricPanel title="Calories consumed" value={formatNumber(dailyAnalytics?.totalCaloriesConsumed)} suffix="" />
          <MetricPanel title="Protein intake" value={formatNumber(dailyAnalytics?.totalProteinConsumed)} suffix="g" />
          <MetricPanel title="Calories burned" value={formatNumber(dailyAnalytics?.totalCaloriesBurned)} suffix="" />
          <MetricPanel title="BMI" value={profile?.bmi ? profile.bmi.toFixed(2) : "--"} suffix="" />
        </div>
        <BmiGauge bmi={profile?.bmi} category={profile?.bmiCategory} />
        <div className="info-strip stacked">
          <div>
            <span>BMI category</span>
            <strong>{profile?.bmiCategory || "UNAVAILABLE"}</strong>
          </div>
          <div>
            <span>Workout completions</span>
            <strong>{formatNumber(dailyAnalytics?.workoutsCompleted)}</strong>
          </div>
          <div>
            <span>Account mode</span>
            <strong>{profile?.personalUse ? "Personal use" : `Under ${profile?.assignedTrainerName || profile?.assignedTrainerCode}`}</strong>
          </div>
          <div>
            <span>Gym</span>
            <strong>{profile?.gymName ? `${profile.gymName} (${profile.gymCode})` : "No gym linked"}</strong>
          </div>
        </div>
      </SectionPanel>

      <SectionPanel
        title={session.role === "TRAINER" ? "Client Monitoring & Performance Analytics" : "Personal Fitness Analytics"}
        subtitle={session.role === "TRAINER" ? "Dynamic performance view for the selected member" : "Last 7 days of calories, workouts, and body metrics"}
      >
        <div className="analytics-grid">
          <ChartCard title={session.role === "TRAINER" ? "Weekly Performance" : "Weekly Calories Burned"}>
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="label" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="caloriesBurned" name="Calories burned" fill="#1d6584" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>

          <ChartCard title="Workout Completion Trend">
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="label" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="workoutsCompleted" name="Workouts" stroke="#2ab08b" strokeWidth={3} dot={{ r: 4 }} />
              </LineChart>
            </ResponsiveContainer>
          </ChartCard>

          <ChartCard title="Workout Distribution">
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={distributionData} dataKey="value" nameKey="name" innerRadius={62} outerRadius={92} paddingAngle={4}>
                  {distributionData.map((entry, index) => (
                    <Cell key={entry.name} fill={PIE_COLORS[index % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </ChartCard>

          <ChartCard title="Weekly Summary">
            <div className="goal-status-grid">
              <MetricPanel title="Completed workouts" value={formatNumber(completionTotal)} suffix="" />
              <MetricPanel title="Calories burned" value={formatNumber(weeklyCaloriesBurned)} suffix="" />
              <MetricPanel title="Current BMI" value={profile?.bmi ? profile.bmi.toFixed(2) : "--"} suffix="" />
            </div>
          </ChartCard>
        </div>
      </SectionPanel>

      {session.role === "TRAINER" && (
        <SectionPanel title="Recent Activities" subtitle="Latest workouts for the selected member">
          <div className="activity-table">
            <div className="activity-row header">
              <strong>Workout</strong>
              <strong>Calories</strong>
              <strong>Date</strong>
              <strong>Status</strong>
            </div>
            {recentActivities.length === 0 ? (
              <div className="empty-state">No recent workout activity yet.</div>
            ) : recentActivities.map((activity) => (
              <div className="activity-row" key={`${activity.workout}-${activity.date}`}>
                <span>{activity.workout}</span>
                <span>{formatNumber(activity.calories)}</span>
                <span>{activity.date}</span>
                <span>{activity.status}</span>
              </div>
            ))}
          </div>
        </SectionPanel>
      )}

      <SectionPanel title="Weekly trend" subtitle="Calories, protein, and workouts for the current week">
        {weeklyProgress.length === 0 ? (
          <div className="empty-state">No weekly data available yet.</div>
        ) : (
          <div className="weekly-table">
            {weeklyProgress.map((item) => (
              <div key={item.date} className="weekly-row">
                <strong>{item.date}</strong>
                <span>{formatNumber(item.caloriesConsumed)} cal</span>
                <span>{formatNumber(item.proteinConsumed)} g protein</span>
                <span>{formatNumber(item.workoutsCompleted)} workouts</span>
              </div>
            ))}
          </div>
        )}
      </SectionPanel>
    </div>
  );
}

function SectionPanel({ title, subtitle, children }) {
  return (
    <section className="section-panel">
      <div className="section-head">
        <h2>{title}</h2>
        <p>{subtitle}</p>
      </div>
      {children}
    </section>
  );
}

function MetricPanel({ title, value, suffix }) {
  return (
    <div className="metric-panel">
      <span>{title}</span>
      <strong>{value}{value !== "--" && suffix ? ` ${suffix}` : ""}</strong>
    </div>
  );
}

function BmiGauge({ bmi, category }) {
  const numericBmi = Number(bmi || 0);
  const percent = Math.max(0, Math.min(100, Math.round((numericBmi / 40) * 100)));
  return (
    <div className="bmi-gauge-wrap">
      <div className="bmi-gauge" style={{ "--bmi-progress": `${percent}%` }}>
        <strong>{bmi ? numericBmi.toFixed(1) : "--"}</strong>
        <span>BMI</span>
      </div>
      <div>
        <h3>{category || "UNAVAILABLE"}</h3>
        <p>BMI history follows your saved height and weight updates across dashboard refreshes.</p>
      </div>
    </div>
  );
}

function ChartCard({ title, children }) {
  return (
    <div className="chart-card">
      <h3>{title}</h3>
      {children}
    </div>
  );
}

function HeroPoint({ title, text }) {
  return (
    <div className="hero-point">
      <strong>{title}</strong>
      <p>{text}</p>
    </div>
  );
}

function StatusBanner({ status }) {
  return <div className={`status-banner ${status.tone}`}>{status.message}</div>;
}

function sectionTitle(section) {
  switch (section) {
    case "profile":
      return "Profile";
    case "membership":
      return "Membership";
    case "workouts":
      return "Workout Log";
    case "diet":
      return "Diet Log";
    case "support":
      return "Support";
    case "notifications":
      return "Notifications";
    case "trainer-center":
      return "Trainer Center";
    case "admin":
      return "Admin Panel";
    default:
      return "Home";
  }
}

function computeWeekStart(dateString) {
  const date = new Date(dateString);
  const day = date.getDay();
  const diff = date.getDate() - day + (day === 0 ? -6 : 1);
  const monday = new Date(date);
  monday.setDate(diff);
  return monday.toISOString().slice(0, 10);
}

function addDays(dateString, days) {
  const date = new Date(dateString);
  date.setDate(date.getDate() + days);
  return date.toISOString().slice(0, 10);
}

function mergeDailyDietTotals(dailyAnalytics, dailyDiet) {
  if (!dailyDiet) {
    return dailyAnalytics;
  }
  return {
    ...(dailyAnalytics || {}),
    totalCaloriesConsumed: Number(dailyDiet.totalCalories || 0),
    totalProteinConsumed: Number(dailyDiet.totalProtein || 0)
  };
}

function mergeWeeklyDietTotals(weeklyAnalytics, weeklyDiet) {
  if (!weeklyAnalytics?.progress || !weeklyDiet) {
    return weeklyAnalytics;
  }
  const totalsByDate = new Map(
    weeklyDiet.map((item) => [item.date, item])
  );
  return {
    ...weeklyAnalytics,
    progress: weeklyAnalytics.progress.map((item) => {
      const dietTotals = totalsByDate.get(item.date);
      if (!dietTotals) {
        return item;
      }
      return {
        ...item,
        caloriesConsumed: Number(dietTotals.totalCalories || 0),
        proteinConsumed: Number(dietTotals.totalProtein || 0)
      };
    })
  };
}

function numberOrNull(value) {
  return value === "" ? null : Number(value);
}

function formatNumber(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "--";
  }
  return Number(value).toLocaleString();
}

function notificationDate(notification) {
  return String(notification.createdAt || "").slice(0, 10);
}

function validatePasswordPolicy(password) {
  return /[A-Z]/.test(password) && /\d/.test(password) && /[^A-Za-z0-9]/.test(password);
}

function membershipBenefits(plan) {
  const name = String(plan?.name || "").trim().toLowerCase();
  if (name === "standard") {
    return "Everything in Basic, 3-month trainer continuity, extended progress history, workout and diet plan reviews.";
  }
  if (name === "premium") {
    return "Everything in Standard, 6-month membership, priority trainer follow-up, richer progress comparison, diet adherence tracking.";
  }
  if (name === "elite") {
    return "Everything in Premium, 12-month membership, long-term transformation tracking, highest priority support, full trainer-led planning.";
  }
  return "Gym access under selected trainer, member profile, BMI dashboard, workout log, diet log, notifications, and progress analytics.";
}

function buildWeeklyChartData(weeklyProgress) {
  return weeklyProgress.map((item) => {
    return {
      label: String(item.date || "").slice(5),
      date: item.date,
      caloriesBurned: Number(item.caloriesBurned || 0),
      workoutsCompleted: Number(item.workoutsCompleted || 0)
    };
  });
}

function buildWorkoutDistribution(workouts) {
  const required = ["Cardio", "Strength", "HIIT", "Flexibility"];
  const counts = workouts.reduce((accumulator, workout) => {
    const category = normalizeCategory(workout.category);
    accumulator[category] = (accumulator[category] || 0) + 1;
    return accumulator;
  }, {});
  const data = required.map((name) => ({ name, value: counts[name] || 0 }));
  const hasData = data.some((item) => item.value > 0);
  return hasData ? data : required.map((name) => ({ name, value: 1 }));
}

function normalizeCategory(category) {
  const value = String(category || "").toLowerCase();
  if (value.includes("cardio") || value.includes("running") || value.includes("cycling")) {
    return "Cardio";
  }
  if (value.includes("hiit")) {
    return "HIIT";
  }
  if (value.includes("flex") || value.includes("yoga") || value.includes("pilates")) {
    return "Flexibility";
  }
  return "Strength";
}

function normalizeDifficulty(value) {
  const difficulty = String(value || "").toUpperCase();
  if (difficulty === "BEGINNER") {
    return "BEGINNER";
  }
  if (difficulty === "ADVANCED") {
    return "ADVANCED";
  }
  return "INTERMEDIATE";
}

function normalizeCode(value) {
  return String(value || "").trim().toUpperCase();
}

function resolveCatalog(result, fallback) {
  if (result.status !== "fulfilled" || !Array.isArray(result.value) || result.value.length === 0) {
    return fallback;
  }
  return result.value;
}

function resolveGymOptions(gyms) {
  const defaults = defaultGymOptions();
  if (!Array.isArray(gyms) || gyms.length === 0) {
    return defaults;
  }
  const merged = new Map(defaults.map((gym) => [normalizeCode(gym.gymCode), gym]));
  gyms
    .filter((gym) => gym?.gymCode && gym?.gymName && gym.active !== false)
    .forEach((gym) => merged.set(normalizeCode(gym.gymCode), gym));
  return Array.from(merged.values()).sort((first, second) => first.gymName.localeCompare(second.gymName));
}

function defaultGymOptions() {
  return [
    { gymCode: "IP101", gymName: "Iron Pulse Fitness" },
    { gymCode: "TS102", gymName: "Titan Strength Club" },
    { gymCode: "FZ103", gymName: "FlexZone Gym" },
    { gymCode: "EM104", gymName: "Elite Muscle Factory" },
    { gymCode: "BM105", gymName: "Beast Mode Fitness" },
    { gymCode: "PC106", gymName: "PowerCore Gym" },
    { gymCode: "UF107", gymName: "UrbanFit Studio" },
    { gymCode: "AS108", gymName: "Alpha Strength Arena" },
    { gymCode: "ZH109", gymName: "Zenith Fitness Hub" },
    { gymCode: "SI110", gymName: "Spartan Iron Club" }
  ].sort((first, second) => first.gymName.localeCompare(second.gymName));
}

function defaultFoodCatalog() {
  return [
    foodItem("Egg", 70, 6, "Enter quantity as number of large eggs", "large egg", "1 large egg", "Protein", 0.6, 5, 0),
    foodItem("Chicken Breast", 1.65, 0.31, "Enter quantity in grams", "g", "100 g", "Protein", 0, 0.036, 0),
    foodItem("Fish (Salmon)", 2.08, 0.2, "Enter quantity in grams", "g", "100 g", "Protein", 0, 0.13, 0),
    foodItem("Paneer", 2.65, 0.18, "Enter quantity in grams", "g", "100 g", "Dairy", 0.012, 0.20, 0),
    foodItem("Tofu", 1.44, 0.15, "Enter quantity in grams", "g", "100 g", "Protein", 0.028, 0.087, 0.023),
    foodItem("Milk", 0.42, 0.034, "Enter quantity in milliliters", "ml", "100 ml", "Dairy", 0.05, 0.01, 0),
    foodItem("White Rice", 1.3, 0.024, "Enter quantity in grams", "g", "100 g cooked", "Grain", 0.28, 0.003, 0.004),
    foodItem("Chapati", 120, 3, "Enter quantity as number of medium chapatis", "medium chapati", "1 medium", "Grain", 18, 3.7, 3),
    foodItem("Banana", 105, 1.3, "Enter quantity as number of medium bananas", "medium banana", "1 medium", "Fruit", 27, 0.4, 3.1),
    foodItem("Oats", 3.89, 0.17, "Enter quantity in grams", "g", "100 g", "Grain", 0.663, 0.069, 0.106)
  ];
}

function foodItem(foodName, caloriesPerUnit, proteinPerUnit, quantityHint, servingUnit, quantityReference,
  category, carbsPerUnit, fatPerUnit, fiberPerUnit) {
  return {
    foodName,
    caloriesPerUnit,
    proteinPerUnit,
    quantityHint,
    servingUnit,
    quantityReference,
    category,
    carbsPerUnit,
    fatPerUnit,
    fiberPerUnit
  };
}

function defaultWorkoutCatalog() {
  return [
    workoutItem("Push-Ups", "Strength", "3 x 15", 40, "Beginner", "No"),
    workoutItem("Squats", "Strength", "4 x 12", 50, "Beginner", "No"),
    workoutItem("Crunches", "Core", "3 x 20", 35, "Beginner", "No"),
    workoutItem("Bench Press", "Strength", "4 x 10", 75, "Intermediate", "Yes"),
    workoutItem("Running", "Cardio", "Full Body", 350, "Intermediate", "No"),
    workoutItem("Cycling", "Cardio", "Legs", 280, "Beginner", "Bicycle"),
    workoutItem("Yoga", "Flexibility", "Full Body", 120, "Beginner", "Mat"),
    workoutItem("Burpees", "HIIT", "Full Body", 180, "Advanced", "No"),
    workoutItem("Mountain Climbers", "HIIT", "Core, Legs", 140, "Intermediate", "No"),
    workoutItem("Elliptical Trainer", "Cardio", "Full Body", 220, "Beginner", "Machine")
  ];
}

function workoutItem(workoutName, category, mainMuscleTarget, caloriesBurnedPer30Minutes, difficulty, equipmentNeeded) {
  return { workoutName, category, mainMuscleTarget, caloriesBurnedPer30Minutes, difficulty, equipmentNeeded };
}

function sectionForRole(role) {
  if (role === "ADMIN") {
    return "admin";
  }
  return "home";
}

function routeForRole(role) {
  if (role === "ADMIN") {
    return "/admin/dashboard";
  }
  if (role === "TRAINER") {
    return "/trainer/home";
  }
  return "/user/home";
}

function pushRoleRoute(role) {
  window.history.pushState({}, "", routeForRole(role));
}

export default App;
