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

    // COUNT TOTAL DEPOSIT
    let totalDeposit = 0;
    for (let j = 0; j < parsed.entries.length; j++) {
        if (parsed.entries[j].sign == "+") {
            totalDeposit += parseInt(parsed.entries[j].amount);
        }
    }


    // SHOW ALL EXISTING RECORDS 
    $("#recordList").append(`
        <li>
            <a href="expences.html?title=${key}">
                <p class="record-name">${key}</p>
                <p class="record-amount">= ${totalDeposit}</p>
                <p class="price">></p>
            </a>
        </li>
    `);
 
}




// ADD A RECORD
$("#addRecord").click(function () {
    let recordName = $("#recordName").val();

    if (recordName != "") {
        let obj = {
            title: recordName,
            entries: [],
        };
        lset(recordName, JSON.stringify(obj));
    }

    let key = recordName;
    let parsed = JSON.parse(localStorage.getItem(key));

    let totalDeposit = 0;

    // CREATE HTML FOR NEW RECORD
    let addhtml = $(`
        <li style="display:none">
            <a href="expences.html?title=${key}">
                <p class="record-name">${key}</p>
                <p class="record-amount">= ${totalDeposit}</p>
                <p class="price">></p>
            </a>
        </li>
    `);

    // APPEND AND SLIDE DOWN
    $("#recordList").append(addhtml);
    addhtml.slideDown(200);

    // CLEAR INPUT
    $("#recordName").val("");

    // INCREASE RECORD COUNT 
    $("#recordCount").text(parseInt($("#recordCount").text()) + 1);
});



// COUNT TOTAL RECORDS & TOTAL EXPENSE
let totalRecords = 0;
let totalExpense = 0;
for (let i = 0; i < localStorage.length; i++) {
    let key = localStorage.key(i);
    let parsed = JSON.parse(localStorage.getItem(key));
    totalRecords++;
    
    for (let j = 0; j < parsed.entries.length; j++) {
        if (parsed.entries[j].sign == "-") {
            totalExpense += parseInt(parsed.entries[j].amount);
        }
    }

}
$("#recordCount").text(totalRecords);
$("#expenseCount").text(totalExpense);



// EXPENSES.HTML PAGE----------------------------------------------

// GET TITLE FROM URL
const params = new URLSearchParams(window.location.search);
const getTitle = params.get("title");


// SHOW EXPENSES 
for (let i = 0; i < localStorage.length; i++) {
    let key = localStorage.key(i);
    let parsed = JSON.parse(localStorage.getItem(key));
    

    // CHANGE BAR TITLE
    $("#recordTitle").val(getTitle);

    for(let j = 0; j < parsed.entries.length; j++){
        if (key == getTitle) {
            // console.log(parsed.title);
            // console.log(parsed.entries[j].name);
            // console.log(parsed.entries[j].sign);
            // console.log(parsed.entries[j].amount);

            // SHOW ENTRIES
            $(".expenses-container").append(`
                <div class="record">
                    <input type="text" id="recordName" value="${parsed.entries[j].name}" readonly>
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
}// show expenses ends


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


// ADD ENTRY IF PLUS [+]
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

    // localStorage update
    parsed.entries.push(obj);
    lset(tourKey, JSON.stringify(parsed));

    // window.location.href = "expences.html?title=" + tourKey;

    // SCROLL DOWN 
    $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

    // ADD NEW ENTRY [+] (SMOOTH APPEND)
    let color = sign === "+" ? "var(--success)" : "var(--danger)";
    let $newRecord = $(`
        <div class="record" style="display:none">
            <input type="text" value="${entryName}" readonly>
            <input type="text" value="${sign}" readonly>
            <input type="text" value="${entryAmount}" style="color:${color}" readonly>
        </div>
    `);

    $(".expenses-container").append($newRecord);
    $newRecord.slideDown(200); 

    // UPDATE TOTAL DEPOSIT 
    $("#totalDeposit").text(parseInt($("#totalDeposit").text()) + parseInt(entryAmount));

    // input clear
    $("#entryName").val("");
    $("#entryAmount").val("");
});


// ADD ENTRY IF MINUS [-]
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

    // window.location.href = "expences.html?title=" + tourKey;
    
    // SCROLL DOWN 
    $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

    // ADD NEW ENTRY [-] (SMOOTH APPEND)
   let color = sign === "+" ? "var(--success)" : "var(--danger)";
    let $newRecord = $(`
        <div class="record" style="display:none">
            <input type="text" value="${entryName}" readonly>
            <input type="text" value="${sign}" style="color:${color}" readonly>
            <input type="text" value="${entryAmount}" style="color:${color}" readonly>
        </div>
    `);

    $(".expenses-container").append($newRecord);
    $newRecord.slideDown(200); 


    // UPDATE TOTAL EXPENSE
    $("#totalExpense").text(parseInt($("#totalExpense").text()) + parseInt(entryAmount));


    // input clear
    $("#entryName").val("");
    $("#entryAmount").val("");

})


// TOTAL [=]
$("#equal").click(() => {
    var total = 0;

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
    let sign = total < 0 ? "-" : "+";
    let style = "font-family : fontSB; font-size : 1.1rem;";
    let color = total < 0 ? "var(--danger)" : "var(--success)";
    let totalHtml = `
        <hr class="total-hr" style="display:none; border-color:${color};">
        <div class="record" id="totalRecord" style="display:none">
            <input type="text" id="recordName" value="Remaining" readonly style="${style}" >
            <input type="text" id="recordSign" value="${sign}" readonly style="${style}">
            <input type="text" id="recordValue" value="${Math.abs(parseInt(total))}" style="color:${color}" readonly style="${style}">
        </div>
    `;

    $(".expenses-container").append(totalHtml);

    // animate
    $(".total-hr").fadeIn(200);
    $("#totalRecord").slideDown(200);

});



// EDIT A ENTRY 
$("#recordName").dblclick(function() {
    var oldData = $(this).val();

    $(this).removeAttr("readonly").focus(); 

    $(this).one("blur", function() {
        $(this).attr("readonly", true); 

        let newTitle = $(this).val(); 
        let oldTitle = oldData;

        // console.log("Key renamed:", oldTitle, "→", newTitle);

        

    });
});













































// jQuery ENDS--------------------------------------------
})