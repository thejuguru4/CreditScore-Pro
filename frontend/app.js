"use strict";
const btn = document.getElementById("checkBtn");
const result = document.getElementById("result");
const numCardsInput = document.getElementById("numCreditCards");
const cardsContainer = document.getElementById("cardsContainer");
const totalAccountsInput = document.getElementById("totalAccounts");
const accountsContainer = document.getElementById("accountsContainer");
function getVal(id) {
    return document.getElementById(id).value || "0";
}
function getNum(id) {
    return parseFloat(getVal(id)) || 0;
}
// When user types number of cards, create that many card boxes
numCardsInput.addEventListener("input", () => {
    const n = parseInt(numCardsInput.value) || 0;
    cardsContainer.innerHTML = "";
    for (let i = 1; i <= Math.min(n, 10); i++) {
        cardsContainer.innerHTML += `
      <div class="card-box">
        <h3>Card #${i}</h3>
        <div class="row">
          <div><label>Balance (money owed)</label><input id="cardBalance${i}" type="number" placeholder="e.g. 15000"></div>
          <div><label>Limit (max borrowable)</label><input id="cardLimit${i}" type="number" placeholder="e.g. 50000"></div>
        </div>
      </div>`;
    }
});
// When user types total accounts, create that many age boxes
totalAccountsInput.addEventListener("input", () => {
    const n = parseInt(totalAccountsInput.value) || 0;
    accountsContainer.innerHTML = "";
    for (let i = 1; i <= Math.min(n, 20); i++) {
        accountsContainer.innerHTML += `
      <div class="row"><div><label>Account #${i} age (months)</label><input id="accAge${i}" type="number" placeholder="e.g. 24"></div></div>`;
    }
});
btn.addEventListener("click", async () => {
    result.style.display = "block";
    result.innerHTML = "Calculating...";
    // Sum all cards - exactly like your Java for-loop did
    const numCards = getNum("numCreditCards");
    let totalBalance = 0, totalLimit = 0;
    for (let i = 1; i <= numCards; i++) {
        totalBalance += getNum(`cardBalance${i}`);
        totalLimit += getNum(`cardLimit${i}`);
    }
    // Average all accounts - exactly like your Java did
    const totalAccounts = getNum("totalAccounts");
    let totalAge = 0;
    for (let i = 1; i <= totalAccounts; i++) {
        totalAge += getNum(`accAge${i}`);
    }
    const avgMonths = totalAccounts > 0 ? totalAge / totalAccounts : 0;
    const body = [
        getVal("country"),
        getVal("late30"), getVal("late60"), getVal("late90"), getVal("derogatory"),
        getVal("numCreditCards"),
        totalBalance.toString(), totalLimit.toString(),
        getVal("loanRemaining"), getVal("loanOriginal"),
        getVal("oldestMonths"), avgMonths.toString(),
        getVal("inquiries12m"), getVal("newestMonths")
    ].join(",");
    try {
        const res = await fetch("http://localhost:8080/calculate", { method: "POST", body: body });
        const data = await res.json();
        if (data.error)
            throw new Error(data.error);
        let html = `<h2>Results for ${data.country}</h2>
      <p style="font-size:13px;color:#64748b">Total Balance: ${totalBalance} • Total Limit: ${totalLimit} • Avg Age: ${avgMonths.toFixed(1)} months</p>`;
        if (data.fico !== -1)
            html += `<div class="score-card"><span>FICO (${data.ficoMin}-${data.ficoMax})</span><b>${data.fico}</b></div>`;
        if (data.experian !== -1)
            html += `<div class="score-card"><span>Experian (${data.expMin}-${data.expMax})</span><b>${data.experian}</b></div>`;
        if (data.transunion !== -1)
            html += `<div class="score-card"><span>TransUnion (${data.tuMin}-${data.tuMax})</span><b>${data.transunion}</b></div>`;
        if (data.equifax !== -1)
            html += `<div class="score-card"><span>Equifax (${data.eqMin}-${data.eqMax})</span><b>${data.equifax}</b></div>`;
        result.innerHTML = html;
    }
    catch (e) {
        result.innerHTML = "Backend not running. Start Java Terminal first.";
    }
});//not end ,add more features
