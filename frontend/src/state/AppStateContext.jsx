import { createContext, useContext, useEffect, useMemo } from "react";
import { Provider, useDispatch, useSelector } from "react-redux";
import {
  SESSION_KEY,
  setCurrentSection as setCurrentSectionAction,
  setSession as setSessionAction,
  setStatus as setStatusAction,
  store
} from "./store";

const AppStateContext = createContext(null);

export function AppStateProvider({ children }) {
  return (
    <Provider store={store}>
      <AppStateBridge>{children}</AppStateBridge>
    </Provider>
  );
}

function AppStateBridge({ children }) {
  const dispatch = useDispatch();
  const session = useSelector((state) => state.app.session);
  const currentSection = useSelector((state) => state.app.currentSection);
  const status = useSelector((state) => state.app.status);

  useEffect(() => {
    if (!session) {
      localStorage.removeItem(SESSION_KEY);
      return;
    }
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  }, [session]);

  const value = useMemo(() => ({
    session,
    setSession: (nextSession) => dispatch(setSessionAction(nextSession)),
    currentSection,
    setCurrentSection: (section) => dispatch(setCurrentSectionAction(section)),
    status,
    setStatus: (nextStatus) => dispatch(setStatusAction(nextStatus))
  }), [dispatch, session, currentSection, status]);

  return (
    <AppStateContext.Provider value={value}>
      {children}
    </AppStateContext.Provider>
  );
}

export function useAppState() {
  const context = useContext(AppStateContext);
  if (!context) {
    throw new Error("useAppState must be used inside AppStateProvider");
  }
  return context;
}
