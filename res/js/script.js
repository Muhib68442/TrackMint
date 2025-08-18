// MAIN JS FILE 


// DECALRE ALIAS FUNCTIONS 
function lset(key, value){
    localStorage.setItem(key, value);
}
function lget(key){
    return localStorage.getItem(key);
}




console.log("script.js Loaded");
$(document).ready(function () {
  // jQuery STARTS--------------------------------------------
console.clear();


// SHOW EXISTING RECORDS
for (let i = 0; i < localStorage.length; i++) {
    let key = localStorage.key(i);
    let parsed = JSON.parse(localStorage.getItem(key));

    // console.log("Title:", parsed.title);

    $("#recordList").append(`
            <li>
                <a href="expences.html?title=${key}">
                    <p class="record-name">${key}</p>
                    
                    <p class="record-name">></p>

                </a>
            </li>
        `);
}



// ADD A RECORD
$("#addRecord").click(function () {
    let recordName = $("#recordName").val();
    // alert(recordName);

    if (recordName != "") {
        let obj = {
            title: recordName,
            entries: [],
        };
        lset(recordName, JSON.stringify(obj));
        window.location.href = "index.html";
    }
})
















// EXPENSES.HTML PAGE------------------

// GET Title from URL
const params = new URLSearchParams(window.location.search);
const getTitle = params.get("title");


// SHOW EXPENSES
for (let i = 0; i < localStorage.length; i++) {
    let key = localStorage.key(i);
    let parsed = JSON.parse(localStorage.getItem(key));
    

    // CHANGE BAR TITLE
    $("#recordTitle").val(getTitle);

    // console.log(parsed.title, getTitle);
    for(let j = 0; j < parsed.entries.length; j++){
        if (key == getTitle) {
            // console.log(parsed.title);
            // console.log(parsed.entries[j].name);
            // console.log(parsed.entries[j].sign);
            // console.log(parsed.entries[j].amount);

            // SHOW ENTRIES
            $(".expenses-container").append(`
                <div class="record">
                    <input type="text" name="record_name" id="recordName" value="${parsed.entries[j].name}" readonly>
                    <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_sign" id="recordSign" value="${parsed.entries[j].sign}" readonly>
                    <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_value" id="recordValue" value="${parsed.entries[j].amount}" readonly>
                </div>
            `);


            // DETERMINE DEPOSIT AND EXPENSE 
            let deposit = 0;
            let expense = 0;
            for (let k = 0; k < parsed.entries.length; k++) {
                if (parsed.entries[k].sign == "+") {
                    deposit += parseInt(parsed.entries[k].amount);
                } else {
                    expense += parseInt(parsed.entries[k].amount);
                }
            }
            $("#totalDeposit").text(deposit);
            $("#totalExpense").text(expense);





        
    }
}
}




// DELETE A RECORD 
$("#deleteRecord").click(() => {
    let sure = confirm(`Are you sure want to delete Record : ${getTitle}`);
    if (sure) {
        localStorage.removeItem(getTitle);
        window.location.href = "index.html";
    }
})


// EDIT A RECORD NAME
function renameLocalStorageKey(oldKey, newKey) {
    let value = localStorage.getItem(oldKey);
    if (value) {
        localStorage.setItem(newKey, value);
        localStorage.removeItem(oldKey);
    }
}
$(document).ready(function () {
    let oldTitle = $("#recordTitle").val(); // start e old title rakhlam

    $("#recordTitle").dblclick(function () {
        $(this).removeAttr("readonly").focus();

        $(this).one("blur", function () {
            $(this).attr("readonly", true);

            let newTitle = $(this).val().trim();

            if (newTitle && newTitle !== oldTitle) {
                renameLocalStorageKey(oldTitle, newTitle);
                oldTitle = newTitle;
                console.log("Key renamed:", oldTitle, "→", newTitle);
            }
        });
    });
});




// ADD ENTRY IF PLUS
$("#plus").click(() => {
    if($("#entryName").val() == "" || $("#entryAmount").val() == "") return;
    let entryName = $("#entryName").val();
    let entryAmount = $("#entryAmount").val();
    let sign = "+";

    let tourKey = $("#recordTitle").val();
    let parsed = JSON.parse(localStorage.getItem(tourKey));
    let obj = {
        name: entryName,
        sign: sign,
        amount: entryAmount,
    };
    parsed.entries.push(obj);
    lset(tourKey, JSON.stringify(parsed));
    window.location.href = "expences.html?title=" + tourKey;
})

// ADD ENTRY IF MINUS
$("#minus").click(() => {
    if($("#entryName").val() == "" || $("#entryAmount").val() == "") return;
    let entryName = $("#entryName").val();
    let entryAmount = $("#entryAmount").val();
    let sign = "-";

    let tourKey = $("#recordTitle").val();
    let parsed = JSON.parse(localStorage.getItem(tourKey));
    let obj = {
        name: entryName,
        sign: sign,
        amount: entryAmount,
    };
    parsed.entries.push(obj);
    lset(tourKey, JSON.stringify(parsed));
    window.location.href = "expences.html?title=" + tourKey;
})


// TOTAL 
$("#equal").click(() => {
    var total = 0;

    // আগের total remove
    $(".expenses-container .total-hr, .expenses-container .record#totalRecord").remove();

    for (let i = 0; i < localStorage.length; i++) {
        let key = localStorage.key(i);
        let parsed = JSON.parse(localStorage.getItem(key));
        if(key != getTitle) continue;

        for (let j = 0; j < parsed.entries.length; j++) {
            if (parsed.entries[j].sign == "+") {
                total += parseInt(parsed.entries[j].amount);
            } else {
                total -= parseInt(parsed.entries[j].amount);
            }
        }
    }

    // append new total
    let color = total < 0 ? "var(--danger)" : "var(--success)";
    $(".expenses-container").append(`
        <hr class="total-hr">
        <div class="record" id="totalRecord">
            <input type="text" name="record_name" id="recordName" value="Total" readonly>
            <input type="text" name="record_sign" id="recordSign" value="" readonly>
            <input type="text"  name="record_value" id="recordValue" value="${total}" style="color: ${color}" readonly>
        </div>
    `);
});












































// jQuery ENDS--------------------------------------------
})