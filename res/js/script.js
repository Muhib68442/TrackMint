// MAIN JS FILE 


// DECALRE ALIAS FUNCTIONS 
function lset(key, value){
    localStorage.setItem(key, value);
}
function lget(key){
    return localStorage.getItem(key);
}



// console.log("script.js Loaded");
$(document).ready(function () {
  // jQuery STARTS--------------------------------------------


// SHOW EXISTING RECORDS
function showExistingRecords(){
    $("#recordList").empty();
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
        <li id="record" class="record">
            <a> 
                <p class="record-name">${key}</p>
                <p class="record-amount">= ${totalDeposit}</p>
                <p class="price">></p>
            </a>
        </li>
    `);
 
}
}
showExistingRecords();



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
        <li style="display:none" class="record">
            <a>
                <p class="record-name">${key}</p>
                <p class="record-amount">= ${totalDeposit}</p>
                <p class="price">></p>
            </a>
        </li>
    `);

    // APPEND AND SLIDE DOWN
    $("#recordList").append(addhtml);
    addhtml.slideDown(200);
    addhtml.find("a").css("background-color", "var(--success)");
    
    

    // Click to the new record
    

    // CLEAR INPUT
    $("#recordName").val("");

    // INCREASE RECORD COUNT 
    $("#recordCount").text(parseInt($("#recordCount").text()) + 1);

});

// COUNT TOTAL RECORDS & TOTAL EXPENSE
function countRecordExpense(){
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
}
countRecordExpense();




var title = '';
$(document).on("click", ".record", function(){

// $(".record").click(function(){
    title = $(this).find("p:first").text();

    $("#index").hide(200);
    $("#expenses").show(200);

    // EXPENSES.HTML PAGE----------------------------------------------

    var getTitle = title;

    // SHOW EXPENSES 
    $(".expenses-container").empty();

    for (let i = 0; i < localStorage.length; i++) {
        let key = localStorage.key(i);
        let parsed = JSON.parse(localStorage.getItem(key));
        

        // CHANGE BAR TITLE
        $("#recordTitle").val(getTitle);

        if (key == getTitle) {
            for(let j = 0; j < parsed.entries.length; j++){

                // SHOW ENTRIES
                $(".expenses-container").append(`
                    <div class="entry">
                        <input type="text" id="recordName" value="${parsed.entries[j].name}" readonly>
                        <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_sign" id="recordSign" value="${parsed.entries[j].sign}" readonly>
                        <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_value" id="recordValue" value="${parsed.entries[j].amount}" readonly>
                    </div>
                `);

                // DETERMINE DEPOSIT AND EXPENSE 
                function determineDepositExpense(){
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
                determineDepositExpense();

               
            }
        }
    }// show expenses ends


    // DELETE A RECORD 
    $("#deleteRecord").click(() => {
        let sure = confirm(`Are you sure want to delete Record : ${getTitle}`);
        if (sure) {
            localStorage.removeItem(getTitle);
            // window.location.href = "index.html";
        }
        $("#backbtn").click();
    })


    // EDIT A RECORD NAME
    function renameLocalStorageKey(oldKey, newKey) {
        let value = localStorage.getItem(oldKey);
        if (value) {
            localStorage.setItem(newKey, value);
            localStorage.removeItem(oldKey);
        }
    }
    let oldTitle = $("#recordTitle").val();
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

        // SCROLL DOWN 
        $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

        // ADD NEW ENTRY [+] (SMOOTH APPEND)
        let color = sign === "+" ? "var(--success)" : "var(--danger)";
        let $newRecord = $(`
            <div class="entry" style="display:none">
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
        
        // SCROLL DOWN 
        $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

        // ADD NEW ENTRY [-] (SMOOTH APPEND)
        let color = sign === "+" ? "var(--success)" : "var(--danger)";
        let $newRecord = $(`
            <div class="entry" style="display:none">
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

        $(".expenses-container .total-hr, .expenses-container .entry#totalRecord").remove();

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
            <div class="entry" id="totalRecord" style="display:none">
                <input type="text" id="recordName" value="Remaining" readonly style="${style}" >
                <input type="text" id="recordSign" value="${sign}" readonly style="${style} color:${color}" >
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


    // Back()
    $("#backbtn").click(function(){
        $("#expenses").hide(200); 
        $("#index").show(200);    
        showExistingRecords();
        countRecordExpense();

    });


})  // Record On-Click ENDS HERE ! ---------------




// SETTINGS, ABOUT - SPA 
$("#settingsBtn").click(function(){
    $("#index").slideUp(200);    
    $("#settings").slideDown(200);   
});


$("#backbtnSettings").click(function(){
    $("#settings").slideUp(200);     
    $("#index").slideDown(200);   
});


$("#aboutBtn").click(function(){
    $("#index").slideUp(200);     
    $("#about").slideDown(200);  
});

$("#backbtnAbout").click(function(){
    $("#about").slideUp(200);     
    $("#index").slideDown(200);   
});





function determineDepositExpense() {
    let tourKey = $("#recordTitle").val();
    let parsed = JSON.parse(localStorage.getItem(tourKey));

    let deposit = 0;
    let expense = 0;

    parsed.entries.forEach(entry => {
        let sign = entry.sign.trim();
        let amount = parseFloat(entry.amount) || 0;

        if (sign === "+") {
            deposit += amount;
        } 
        else if (sign === "-") {
            expense += amount;
        }
    });

    let balance = deposit - expense;

    // UI update
    $("#totalDeposit").text(deposit);
    $("#totalExpense").text(expense);
}

// UPDATE ENTRY COLORS BASED ON SIGN
function updateEntryColors() {
    $(".entry").each(function() {
        let signInput = $(this).find("#recordSign");
        let valueInput = $(this).find("#recordValue");

        let sign = signInput.val().trim();

        if(sign === "-") {
            signInput.css("color", "var(--danger)");
            valueInput.css("color", "var(--danger)");
        } else {
            signInput.css("color", "var(--success)");
            valueInput.css("color", "var(--success)");
        }
    });
}


// EDIT A ENTRY 
$(document).on("dblclick", ".entry input", function(){
    let $input = $(this);
    let oldValue = $input.val();

    $input.removeAttr("readonly").focus();

    $input.one("blur", function() {
        $input.attr("readonly", true); 
        let newValue = $input.val();

        if(newValue !== oldValue){
            // Get current record key (title)
            let tourKey = $("#recordTitle").val();
            let parsed = JSON.parse(localStorage.getItem(tourKey));

            // Find index of this entry
            let index = $input.closest(".entry").index(); 

            // Detect which field is being edited
            if($input.is("#recordName")){
                parsed.entries[index].name = newValue;
            }
            else if($input.is("#recordSign")){
                parsed.entries[index].sign = newValue;
            }
            else if($input.is("#recordValue")){
                parsed.entries[index].amount = newValue;
            }


            // Save back to localStorage
            localStorage.setItem(tourKey, JSON.stringify(parsed));
            // determineDepositExpense();

            console.log("Updated:", oldValue, "→", newValue);

            determineDepositExpense();
            updateEntryColors();

        }
    });
});



// QUICK CALCULATOR 
$("#calculatorBtn").click(function(){
    $(".quick-calc").toggle(200).css("display", "flex");

    if($(".quick-calc").is(":visible")){
        $("#calcInput").focus();
    }
})
$("#calcOutput").click(function(){
    $("#entryAmount").val(  $("#calcOutput").text().replace("= ", "")  );
})
$(".quick-calc").keyup(function(){
    let currentValue = $("#calcInput").val().trim();
    if($("#calcInput").val() === "") {
        $("#calcOutput").text("= 00");
        return;
    }

    try{
        let sum = eval(currentValue);
        console.log(sum);
        $("#calcOutput").text(`= ${sum}`);
    }catch{
        $("#calcOutput").text("= NaN");

    }

    // console.log(sum);
});



// COPY FEATURE 
$("#copyBtn").click(function() {
    let textToCopy = "";
    let totalDeposit = 0;
    let totalExpense = 0;

    // LOOP THE ENTRIES
    $(".expenses-container .entry").each(function() {
        let name   = $(this).find('input[id="recordName"]').val();
        let sign   = $(this).find('input[name="record_sign"]').val();
        let amount = parseFloat($(this).find('input[name="record_value"]').val());

        let formattedName = name.padEnd(20, " ");
        textToCopy += `${formattedName}${sign}${amount}\n`;

        // DETERMINE TOTAL DEPOSIT AND EXPENSE
        if(sign === "+") {
            totalDeposit += amount;
        } else {
            totalExpense += amount;
        }
    });

    // CALCULATE REMAINING
    let remaining = totalDeposit - totalExpense;

    // SUMMARY
    textToCopy += "-".repeat(25) + "\n";
    textToCopy += "Remaining".padEnd(20, " ") + "= " + remaining + "\n";
    textToCopy += "Total Deposit".padEnd(20, " ") + "= " + totalDeposit + "\n";
    textToCopy += "Total Expense".padEnd(20, " ") + "= " + totalExpense + "\n";

    // COPY TO CLIPBOARD
    navigator.clipboard.writeText(textToCopy)
        .then(() => {
            alert("Copied to clipboard ✅");
        })
        .catch(err => {
            console.error("Copy failed:", err);
        });
});

























// jQuery ENDS--------------------------------------------
})