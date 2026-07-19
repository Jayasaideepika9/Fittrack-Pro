import { fireEvent, render, screen } from "@testing-library/react";
import { vi } from "vitest";
import App from "./App";
import { AppStateProvider } from "./state/AppStateContext";
import { SESSION_KEY } from "./state/store";

function renderApp() {
  return render(
    <AppStateProvider>
      <App />
    </AppStateProvider>
  );
}

describe("App authentication flow", () => {
  beforeEach(() => {
    localStorage.clear();
    global.fetch = vi.fn((url) => {
      if (String(url).includes("/auth/gyms")) {
        return Promise.resolve({
          ok: true,
          headers: new Headers({ "content-type": "application/json" }),
          json: () => Promise.resolve([
            { gymName: "PowerCore Gym", gymCode: "PC106" },
            { gymName: "Iron Pulse Fitness", gymCode: "IP101" }
          ])
        });
      }
      if (String(url).includes("/auth/trainers")) {
        return Promise.resolve({
          ok: true,
          headers: new Headers({ "content-type": "application/json" }),
          json: () => Promise.resolve([
            { id: 1, name: "Priya Trainer", trainerCode: "FTP-TR-0001", gymCode: "pc106" },
            { id: 2, name: "Amit Trainer", trainerCode: "FTP-TR-0002", gymCode: "IP101" }
          ])
        });
      }
      if (String(url).includes("/auth/login")) {
        return Promise.resolve({
          ok: true,
          headers: new Headers({ "content-type": "application/json" }),
          json: () => Promise.resolve({
            id: 7,
            name: "Priya Trainer",
            email: "trainer@fittrackpro.com",
            role: "TRAINER",
            trainerCode: "FTP-TR-0001",
            gymName: "PowerCore Gym",
            gymCode: "PC106",
            token: "trainer-token"
          })
        });
      }
      if (String(url).includes("/users/trainer/7")) {
        return Promise.resolve({
          ok: true,
          headers: new Headers({ "content-type": "application/json" }),
          json: () => Promise.resolve([
            {
              id: 22,
              name: "Linked User",
              email: "linked@example.com",
              assignedTrainerName: "Priya Trainer",
              assignedTrainerCode: "FTP-TR-0001",
              personalUse: false,
              gymName: "PowerCore Gym",
              gymCode: "PC106"
            }
          ])
        });
      }
      if (String(url).includes("/users/22")) {
        return Promise.resolve({
          ok: true,
          headers: new Headers({ "content-type": "application/json" }),
          json: () => Promise.resolve({
            id: 22,
            name: "Linked User",
            email: "linked@example.com",
            assignedTrainerName: "Priya Trainer",
            assignedTrainerCode: "FTP-TR-0001",
            personalUse: false,
            gymName: "PowerCore Gym",
            gymCode: "PC106"
          })
        });
      }
      return Promise.resolve({
        ok: true,
        headers: new Headers({ "content-type": "application/json" }),
        json: () => Promise.resolve([])
      });
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  test("renders the login dashboard entry screen", () => {
    renderApp();

    expect(screen.getByText("FitTrack Pro Dashboard")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Login to dashboard" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Register" })).toBeInTheDocument();
  });

  test("starts on login even when an old session exists in storage", () => {
    localStorage.setItem(SESSION_KEY, JSON.stringify({
      id: 7,
      name: "Priya Trainer",
      email: "trainer@fittrackpro.com",
      role: "TRAINER",
      token: "old-token"
    }));

    renderApp();

    expect(screen.getByRole("button", { name: "Login to dashboard" })).toBeInTheDocument();
    expect(screen.queryByText("Trainer Console")).not.toBeInTheDocument();
    expect(localStorage.getItem(SESSION_KEY)).toBeNull();
  });

  test("filters trainer dropdown by selected gym during user registration", async () => {
    renderApp();

    fireEvent.click(screen.getByRole("button", { name: "Register" }));
    fireEvent.change(screen.getByLabelText("Account mode"), {
      target: { value: "TRAINER" }
    });

    expect(screen.getByLabelText("Gym")).toBeInTheDocument();
    expect(screen.getByLabelText("Trainer")).toBeInTheDocument();
    expect(screen.getByLabelText("Trainer")).toBeDisabled();
    expect(screen.getByLabelText("Account mode").compareDocumentPosition(screen.getByLabelText("Gym")))
      .toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(screen.getByLabelText("Gym").compareDocumentPosition(screen.getByLabelText("Trainer")))
      .toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(screen.getByLabelText("Trainer").compareDocumentPosition(screen.getByLabelText("Age")))
      .toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(screen.getByLabelText("Age").compareDocumentPosition(screen.getByLabelText("Height (cm)")))
      .toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(screen.getByLabelText("Height (cm)").compareDocumentPosition(screen.getByLabelText("Weight (kg)")))
      .toBe(Node.DOCUMENT_POSITION_FOLLOWING);

    fireEvent.change(await screen.findByLabelText("Gym"), {
      target: { value: "PC106" }
    });

    expect(screen.getByLabelText("Trainer")).not.toBeDisabled();
    expect(screen.getByRole("option", { name: "Priya Trainer - General Fitness - 0 yrs - 4.5 rating" })).toBeInTheDocument();
    expect(screen.queryByRole("option", { name: "Amit Trainer - FTP-TR-0002" })).not.toBeInTheDocument();
    expect(screen.getByLabelText("Trainer")).toHaveValue("");
  });

  test("shows selected gym details for linked users under trainer center", async () => {
    renderApp();

    fireEvent.change(screen.getByLabelText("Email"), {
      target: { value: "trainer@fittrackpro.com" }
    });
    fireEvent.change(screen.getByLabelText("Password"), {
      target: { value: "Password@1" }
    });
    fireEvent.click(screen.getByRole("button", { name: "Login to dashboard" }));

    fireEvent.click(await screen.findByRole("button", { name: "Trainer Center" }));

    expect(await screen.findByText("Linked User")).toBeInTheDocument();
    expect(screen.getByText("Gym: PowerCore Gym (PC106)")).toBeInTheDocument();
    expect(screen.getByText("Trainer: Priya Trainer (FTP-TR-0001)")).toBeInTheDocument();
    expect(screen.getByRole("option", { name: "Linked User (#22) - PowerCore Gym" })).toBeInTheDocument();
  });
});
