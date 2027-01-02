import { useState, useEffect } from "react";

const API_BASE = "http://localhost:8080/api/v1";
const USER_ID = "256c869b-228a-4697-96ac-373798e0d81e";

const PLANS = [
  { code: "micro-1vcpu-1gb", label: "Micro (1 vCPU - 1 GB RAM)", ratePaise: 500 },
  { code: "standard-2vcpu-4gb", label: "Standard (2 vCPU - 4 GB RAM)", ratePaise: 1500 },
  { code: "pro-4vcpu-8gb", label: "Pro (4 vCPU - 8 GB RAM)", ratePaise: 3000 },
];

export default function App() {
  const [wallet, setWallet] = useState({ balancePaise: 0 });
  const [instances, setInstances] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [serverName, setServerName] = useState("");
  const [selectedPlan, setSelectedPlan] = useState(PLANS[0]);
  const [topupInr, setTopupInr] = useState("500");
  const [error, setError] = useState("");

  const fetchAll = async () => {
    try {
      const [wRes, iRes, tRes] = await Promise.all([
        fetch(`${API_BASE}/users/${USER_ID}/wallet`),
        fetch(`${API_BASE}/users/${USER_ID}/instances`),
        fetch(`${API_BASE}/users/${USER_ID}/transactions`),
      ]);
      setWallet(await wRes.json());
      setInstances(await iRes.json());
      setTransactions(await tRes.json());
    } catch {
      setError("Cannot connect to Honey Cloud API on port 8080.");
    }
  };

  useEffect(() => {
    fetchAll();
    const timer = setInterval(fetchAll, 5000);
    return () => clearInterval(timer);
  }, []);

  const handleTopUp = async (e) => {
    e.preventDefault();
    setError("");
    const amountPaise = Math.round(parseFloat(topupInr) * 100);
    if (!amountPaise || amountPaise <= 0) return;
    await fetch(`${API_BASE}/users/${USER_ID}/topup`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ amountPaise }),
    });
    fetchAll();
  };

  const handleLaunch = async (e) => {
    e.preventDefault();
    if (!serverName.trim()) return;
    setError("");
    const res = await fetch(`${API_BASE}/users/${USER_ID}/instances`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        name: serverName.trim(),
        planCode: selectedPlan.code,
        hourlyRatePaise: selectedPlan.ratePaise,
      }),
    });
    if (!res.ok) setError("Insufficient wallet balance.");
    else setServerName("");
    fetchAll();
  };

  const controlInstance = async (id, action) => {
    setError("");
    const method = action === "terminate" ? "DELETE" : "POST";
    const url = action === "terminate" ? `${API_BASE}/instances/${id}` : `${API_BASE}/instances/${id}/${action}`;
    await fetch(url, { method });
    fetchAll();
  };

  const inr = (p) => `Rs. ${(p / 100).toFixed(2)}`;
  const badge = (s) => (s === "running" ? "#16a34a" : s === "provisioning" ? "#d97706" : s === "stopped" ? "#6b7280" : "#dc2626");

  return (
    <div style={{ fontFamily: "system-ui, sans-serif", background: "#0f172a", color: "#f8fafc", minHeight: "100vh", padding: "2rem" }}>
      <div style={{ maxWidth: "1000px", margin: "0 auto" }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "1rem", marginBottom: "2rem" }}>
          <div>
            <h1 style={{ margin: 0, color: "#fbbf24" }}>Honey Cloud Console</h1>
            <p style={{ margin: "4px 0 0", color: "#94a3b8" }}>founder@honeycloud.in | Chennai Region (ap-south-1)</p>
          </div>
          <div style={{ background: "#1e293b", padding: "1rem 1.5rem", borderRadius: "12px", border: "1px solid #334155", display: "flex", alignItems: "center", gap: "1rem" }}>
            <div>
              <div style={{ fontSize: "0.75rem", color: "#94a3b8" }}>WALLET BALANCE</div>
              <div style={{ fontSize: "1.5rem", fontWeight: "bold", color: "#34d399" }}>{inr(wallet.balancePaise)}</div>
            </div>
            <form onSubmit={handleTopUp} style={{ display: "flex", gap: "0.5rem" }}>
              <input type="number" value={topupInr} onChange={(e) => setTopupInr(e.target.value)} style={{ width:

cd C:\Users\sathi\Downloads\control-plane\honey-cloud-ui
@'
import { useState, useEffect } from "react";

const API_BASE = "http://localhost:8080/api/v1";
const USER_ID = "256c869b-228a-4697-96ac-373798e0d81e";

const PLANS = [
  { code: "micro-1vcpu-1gb", label: "Micro (1 vCPU - 1 GB RAM)", ratePaise: 500 },
  { code: "standard-2vcpu-4gb", label: "Standard (2 vCPU - 4 GB RAM)", ratePaise: 1500 },
  { code: "pro-4vcpu-8gb", label: "Pro (4 vCPU - 8 GB RAM)", ratePaise: 3000 },
];

export default function App() {
  const [wallet, setWallet] = useState({ balancePaise: 0 });
  const [instances, setInstances] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [serverName, setServerName] = useState("");
  const [selectedPlan, setSelectedPlan] = useState(PLANS[0]);
  const [topupInr, setTopupInr] = useState("500");
  const [error, setError] = useState("");

  const fetchAll = async () => {
    try {
      const [wRes, iRes, tRes] = await Promise.all([
        fetch(`${API_BASE}/users/${USER_ID}/wallet`),
        fetch(`${API_BASE}/users/${USER_ID}/instances`),
        fetch(`${API_BASE}/users/${USER_ID}/transactions`),
      ]);
      setWallet(await wRes.json());
      setInstances(await iRes.json());
      setTransactions(await tRes.json());
    } catch {
      setError("Cannot connect to Honey Cloud API on port 8080.");
    }
  };

  useEffect(() => {
    fetchAll();
    const timer = setInterval(fetchAll, 5000);
    return () => clearInterval(timer);
  },);

  const handleTopUp = async (e) => {
    e.preventDefault();
    setError("");
    const amountPaise = Math.round(parseFloat(topupInr) * 100);
    if (!amountPaise || amountPaise <= 0) return;
    await fetch(`${API_BASE}/users/${USER_ID}/topup`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ amountPaise }),
    });
    fetchAll();
  };

  const handleLaunch = async (e) => {
    e.preventDefault();
    if (!serverName.trim()) return;
    setError("");
    const res = await fetch(`${API_BASE}/users/${USER_ID}/instances`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        name: serverName.trim(),
        planCode: selectedPlan.code,
        hourlyRatePaise: selectedPlan.ratePaise,
      }),
    });
    if (!res.ok) setError("Insufficient wallet balance.");
    else setServerName("");
    fetchAll();
  };

  const controlInstance = async (id, action) => {
    setError("");
    const method = action === "terminate" ? "DELETE" : "POST";
    const url = action === "terminate" ? `${API_BASE}/instances/${id}` : `${API_BASE}/instances/${id}/${action}`;
    await fetch(url, { method });
    fetchAll();
  };

  const inr = (p) => `Rs. ${(p / 100).toFixed(2)}`;
  const badge = (s) => (s === "running" ? "#16a34a" : s === "provisioning" ? "#d97706" : s === "stopped" ? "#6b7280" : "#dc2626");
