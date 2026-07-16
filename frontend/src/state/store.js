import { configureStore, createSlice } from "@reduxjs/toolkit";

const SESSION_KEY = "fittrackpro-session";

function sectionFromPath(pathname) {
  if (pathname.startsWith("/admin")) {
    return "admin";
  }
  return "home";
}

const appSlice = createSlice({
  name: "app",
  initialState: {
    session: null,
    currentSection: sectionFromPath(window.location.pathname),
    status: null
  },
  reducers: {
    setSession(state, action) {
      state.session = action.payload;
    },
    setCurrentSection(state, action) {
      state.currentSection = action.payload;
    },
    setStatus(state, action) {
      state.status = action.payload;
    }
  }
});

export const { setSession, setCurrentSection, setStatus } = appSlice.actions;

export const store = configureStore({
  reducer: {
    app: appSlice.reducer
  }
});

export { SESSION_KEY };
