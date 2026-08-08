/**
 * SmartBank Client Controller
 * Communicates with the pure Java 17 REST API server.
 */

let allAccounts = [];
let currentAccNo = "SB-1001";

document.addEventListener("DOMContentLoaded", () => {
    initApp();
});

async function initApp() {
    await fetchAllAccounts();
}

async function fetchAllAccounts() {
    try {
        const res = await fetch("/api/accounts");
        if (!res.ok) throw new Error("Could not connect to Java REST server.");
        const data = await res.json();
        if (data.success && data.accounts) {
            allAccounts = data.accounts;
            populateAccountDropdowns();
            if (allAccounts.length > 0) {
                // Keep selected account or fallback to first
                const existing = allAccounts.find(a => a.accountNumber === currentAccNo);
                if (!existing) currentAccNo = allAccounts[0].accountNumber;
                renderActiveAccount(currentAccNo);
            }
        }
    } catch (err) {
        console.error("Fetch accounts error:", err);
        showToast("Backend Server Offline or Error: " + err.message, "error");
    }
}

function populateAccountDropdowns() {
    const accSelect = document.getElementById("account-select");
    const transferSelect = document.getElementById("transfer-target");

    if (accSelect) {
        accSelect.innerHTML = allAccounts.map(acc => 
            `<option value="${acc.accountNumber}" ${acc.accountNumber === currentAccNo ? 'selected' : ''}>
                ${acc.accountNumber} - ${acc.holderName} (${acc.accountType})
            </option>`
        ).join("");
    }

    if (transferSelect) {
        const recipients = allAccounts.filter(acc => acc.accountNumber !== currentAccNo);
        transferSelect.innerHTML = `<option value="">Select Recipient...</option>` + 
            recipients.map(acc => 
                `<option value="${acc.accountNumber}">
                    ${acc.accountNumber} - ${acc.holderName} (${acc.accountType})
                </option>`
            ).join("");
    }
}

function switchAccount(accountNumber) {
    currentAccNo = accountNumber;
    renderActiveAccount(accountNumber);
    populateAccountDropdowns();
}

function renderActiveAccount(accountNumber) {
    const acc = allAccounts.find(a => a.accountNumber === accountNumber);
    if (!acc) return;

    // Header & Info
    document.getElementById("account-holder-name").textContent = acc.holderName;
    document.getElementById("display-acc-number").textContent = acc.accountNumber;
    document.getElementById("display-acc-type").textContent = acc.accountType;
    document.getElementById("display-balance").textContent = formatCurrency(acc.balance);
    document.getElementById("display-status").textContent = acc.active ? "ACTIVE" : "INACTIVE";

    // Subclass specific fields (Polymorphic attributes)
    const specialInfo = document.getElementById("account-special-info");
    if (acc.accountType === "SAVINGS") {
        specialInfo.innerHTML = `
            <div class="meta-item">
                <span class="meta-title">Annual Interest Rate</span>
                <span class="meta-val">${acc.interestRate || 4.5}% p.a.</span>
            </div>
            <div class="meta-item">
                <span class="meta-title">Minimum Balance</span>
                <span class="meta-val">₹${formatCurrency(acc.minimumBalance || 1000)}</span>
            </div>
            <div class="meta-item">
                <span class="meta-title">Status</span>
                <span class="meta-val status-active">${acc.active ? "ACTIVE" : "INACTIVE"}</span>
            </div>
        `;
    } else if (acc.accountType === "CURRENT") {
        specialInfo.innerHTML = `
            <div class="meta-item">
                <span class="meta-title">Overdraft Limit</span>
                <span class="meta-val">₹${formatCurrency(acc.overdraftLimit || 15000)}</span>
            </div>
            <div class="meta-item">
                <span class="meta-title">Available Overdraft</span>
                <span class="meta-val text-success">₹${formatCurrency(acc.availableOverdraft || 15000)}</span>
            </div>
            <div class="meta-item">
                <span class="meta-title">Status</span>
                <span class="meta-val status-active">${acc.active ? "ACTIVE" : "INACTIVE"}</span>
            </div>
        `;
    }

    // Compute Activity Stats
    const txns = acc.transactions || [];
    let totalDeposits = 0;
    let totalWithdrawals = 0;

    txns.forEach(t => {
        if (t.symbol === "+") totalDeposits += t.amount;
        if (t.symbol === "-") totalWithdrawals += t.amount;
    });

    document.getElementById("stat-total-deposits").textContent = "₹" + formatCurrency(totalDeposits);
    document.getElementById("stat-total-withdrawals").textContent = "₹" + formatCurrency(totalWithdrawals);
    document.getElementById("stat-total-txns").textContent = txns.length;

    // Render Transaction Table
    renderTransactionsTable(txns);
}

function renderTransactionsTable(txns) {
    const tbody = document.getElementById("transactions-tbody");
    if (!tbody) return;

    if (!txns || txns.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">No transactions recorded for this account yet.</td></tr>`;
        return;
    }

    const sorted = [...txns].reverse();
    tbody.innerHTML = sorted.map(t => {
        const badgeClass = t.type.includes("DEPOSIT") ? "txn-badge-deposit" :
                           t.type.includes("WITHDRAWAL") ? "txn-badge-withdrawal" :
                           t.type.includes("TRANSFER") ? "txn-badge-transfer" : "txn-badge-interest";
        const colorClass = t.symbol === "+" ? "text-success" : "text-danger";

        return `
            <tr>
                <td><strong>${t.id}</strong></td>
                <td>${t.timestamp}</td>
                <td><span class="txn-badge ${badgeClass}">${t.displayName}</span></td>
                <td>${escapeHtml(t.description)}</td>
                <td class="${colorClass}"><strong>${t.symbol}₹${formatCurrency(t.amount)}</strong></td>
                <td>₹${formatCurrency(t.balanceAfter)}</td>
            </tr>
        `;
    }).join("");
}

async function handleDeposit(e) {
    e.preventDefault();
    const amount = document.getElementById("deposit-amount").value;
    const description = document.getElementById("deposit-desc").value;

    try {
        const res = await fetch("/api/deposit", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `accountNumber=${encodeURIComponent(currentAccNo)}&amount=${encodeURIComponent(amount)}&description=${encodeURIComponent(description)}`
        });
        const data = await res.json();
        if (data.success) {
            showToast(`✅ Successfully deposited ₹${amount}!`, "success");
            document.getElementById("deposit-amount").value = "";
            await fetchAllAccounts();
        } else {
            showToast(`❌ ${data.error || "Deposit failed."}`, "error");
        }
    } catch (err) {
        showToast("Error processing deposit: " + err.message, "error");
    }
}

async function handleWithdraw(e) {
    e.preventDefault();
    const amount = document.getElementById("withdraw-amount").value;
    const description = document.getElementById("withdraw-desc").value;

    try {
        const res = await fetch("/api/withdraw", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `accountNumber=${encodeURIComponent(currentAccNo)}&amount=${encodeURIComponent(amount)}&description=${encodeURIComponent(description)}`
        });
        const data = await res.json();
        if (data.success) {
            showToast(`✅ Successfully withdrawn ₹${amount}!`, "success");
            document.getElementById("withdraw-amount").value = "";
            await fetchAllAccounts();
        } else {
            showToast(`❌ ${data.error || "Withdrawal failed."}`, "error");
        }
    } catch (err) {
        showToast("Error processing withdrawal: " + err.message, "error");
    }
}

async function handleTransfer(e) {
    e.preventDefault();
    const toAccount = document.getElementById("transfer-target").value;
    const amount = document.getElementById("transfer-amount").value;
    const description = document.getElementById("transfer-desc").value;

    if (!toAccount) {
        showToast("Please select a recipient account.", "error");
        return;
    }

    try {
        const res = await fetch("/api/transfer", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `fromAccount=${encodeURIComponent(currentAccNo)}&toAccount=${encodeURIComponent(toAccount)}&amount=${encodeURIComponent(amount)}&description=${encodeURIComponent(description)}`
        });
        const data = await res.json();
        if (data.success) {
            showToast(`✅ Successfully transferred ₹${amount} to ${toAccount}!`, "success");
            document.getElementById("transfer-amount").value = "";
            await fetchAllAccounts();
        } else {
            showToast(`❌ ${data.error || "Transfer failed."}`, "error");
        }
    } catch (err) {
        showToast("Error processing transfer: " + err.message, "error");
    }
}

async function applyInterest() {
    try {
        const res = await fetch("/api/interest", { method: "POST" });
        const data = await res.json();
        if (data.success) {
            showToast("📈 Annual interest compounded & credited across all eligible accounts!", "success");
            await fetchAllAccounts();
        }
    } catch (err) {
        showToast("Error applying interest: " + err.message, "error");
    }
}

async function handleCreateAccount(e) {
    e.preventDefault();
    const fullName = document.getElementById("new-cust-name").value;
    const email = document.getElementById("new-cust-email").value;
    const phone = document.getElementById("new-cust-phone").value;
    const type = document.getElementById("new-acc-type").value;
    const initialDeposit = document.getElementById("new-initial-deposit").value;

    try {
        const res = await fetch("/api/create-account", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `fullName=${encodeURIComponent(fullName)}&email=${encodeURIComponent(email)}&phone=${encodeURIComponent(phone)}&type=${encodeURIComponent(type)}&initialDeposit=${encodeURIComponent(initialDeposit)}`
        });
        const data = await res.json();
        if (data.success) {
            showToast(`🎉 Account opened successfully! Account: ${data.account.accountNumber}`, "success");
            closeModal('create-account-modal');
            currentAccNo = data.account.accountNumber;
            await fetchAllAccounts();
        } else {
            showToast(`❌ ${data.error || "Account creation failed."}`, "error");
        }
    } catch (err) {
        showToast("Error creating account: " + err.message, "error");
    }
}

function openModal(id) {
    const el = document.getElementById(id);
    if (el) el.classList.remove("hidden");
}

function closeModal(id) {
    const el = document.getElementById(id);
    if (el) el.classList.add("hidden");
}

function handleBackdropClick(e) {
    if (e.target.classList.contains("modal-backdrop")) {
        e.target.classList.add("hidden");
    }
}

function showToast(message, type = "info") {
    const container = document.getElementById("toast-container");
    if (!container) return;
    const toast = document.createElement("div");
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 4000);
}

function formatCurrency(val) {
    return Number(val).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function escapeHtml(str) {
    if (!str) return "";
    return str.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
}
