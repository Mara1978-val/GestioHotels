/* ============================================================================
 * Gestió de Reserves d'Hotel — versió web
 * Port fidel a la lògica de GestioReservesHotel.java
 * ========================================================================== */

// --- Constants (iguals que al programa Java) ---
const N_ESTANDARD = 30;
const N_SUITE = 20;
const N_DELUXE = 10;
const IVA = 21;

// --- Dades inicials ---
const preusHabitacions = {
    "Estàndard": 50,
    "Suite": 100,
    "Deluxe": 150
};

const preusServeis = {
    "Esmorzar": 10,
    "Gimnàs": 15,
    "Spa": 20,
    "Piscina": 25
};

const disponibilitatTipusHabitacio = {
    "Estàndard": N_ESTANDARD,
    "Suite": N_SUITE,
    "Deluxe": N_DELUXE
};

const capacitatInicial = { ...disponibilitatTipusHabitacio };

// Reserves amb el codi com a clau: { tipus, preuTotal, serveis[] }
const reserves = new Map();

let filtreTipus = "Totes";

// --- Funcions de lògica (mateixes que al Java) ---

// Genera un codi de reserva únic de tres xifres (entre 100 i 999)
function generarCodiReserva() {
    let codi;
    do {
        codi = Math.floor(Math.random() * 900) + 100;
    } while (reserves.has(codi));
    return codi;
}

// Calcula el preu total: habitació + serveis, més IVA del 21%
function calcularPreuTotal(tipusHabitacio, serveisSeleccionats) {
    let preuTotal = preusHabitacions[tipusHabitacio];
    for (const servei of serveisSeleccionats) {
        preuTotal += preusServeis[servei];
    }
    preuTotal *= (1 + IVA / 100);
    return preuTotal;
}

// Reserva una habitació si n'hi ha disponibilitat. Retorna la reserva o null.
function reservarHabitacio(tipusHabitacio, serveisSeleccionats) {
    if (disponibilitatTipusHabitacio[tipusHabitacio] <= 0) {
        return null;
    }
    const preuTotal = calcularPreuTotal(tipusHabitacio, serveisSeleccionats);
    const codiReserva = generarCodiReserva();

    reserves.set(codiReserva, {
        tipus: tipusHabitacio,
        preuTotal: preuTotal,
        serveis: [...serveisSeleccionats]
    });

    disponibilitatTipusHabitacio[tipusHabitacio] -= 1;
    return { codi: codiReserva, preuTotal: preuTotal };
}

// Allibera una habitació amb el codi de reserva. Retorna true si existeix.
function alliberarHabitacio(codiReserva) {
    const reserva = reserves.get(codiReserva);
    if (!reserva) {
        return false;
    }
    reserves.delete(codiReserva);
    disponibilitatTipusHabitacio[reserva.tipus] += 1;
    return true;
}

// --- Utilitats de presentació ---
function formatPreu(valor) {
    return valor.toFixed(2).replace(".", ",") + " €";
}

function escapar(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}

function mostrarResultat(element, tipus, contingut) {
    element.hidden = false;
    element.className = "resultat " + tipus;
    element.innerHTML = contingut;
}

// --- Renderitzat ---

// Targetes de disponibilitat (opció 3 del menú)
function renderitzarDisponibilitat() {
    const contenidor = document.getElementById("targetesDisponibilitat");
    contenidor.innerHTML = "";

    for (const tipus of Object.keys(preusHabitacions)) {
        const lliures = disponibilitatTipusHabitacio[tipus];
        const ocupades = capacitatInicial[tipus] - lliures;
        const esgotat = lliures === 0;

        const targeta = document.createElement("div");
        targeta.className = "targeta" + (esgotat ? " esgotat" : "");
        targeta.innerHTML = `
            <h3>${escapar(tipus)}</h3>
            <div class="xifres">
                <div class="dada"><b>${lliures}</b><span>Lliures</span></div>
                <div class="dada"><b>${ocupades}</b><span>Ocupades</span></div>
            </div>
            <div class="preu">${formatPreu(preusHabitacions[tipus])} per nit</div>
        `;
        contenidor.appendChild(targeta);
    }
}

// Opcions de tipus d'habitació i serveis del formulari de reserva
function renderitzarOpcionsReserva() {
    const contenidorTipus = document.getElementById("tipusHabitacio");
    const contingutTipus = [];

    for (const tipus of Object.keys(preusHabitacions)) {
        const lliures = disponibilitatTipusHabitacio[tipus];
        const esgotat = lliures <= 0;
        contingutTipus.push(`
            <label class="opcio${esgotat ? " desactivada" : ""}">
                <input type="radio" name="tipus" value="${escapar(tipus)}"
                       ${esgotat ? "disabled" : ""}>
                <span>${escapar(tipus)}</span>
                <span class="detall">${esgotat ? "Esgotat" : lliures + " lliures · " + formatPreu(preusHabitacions[tipus]) + "/nit"}</span>
            </label>
        `);
    }
    contenidorTipus.innerHTML = contingutTipus.join("");

    const contingutServeis = [];
    for (const servei of Object.keys(preusServeis)) {
        contingutServeis.push(`
            <label class="opcio">
                <input type="checkbox" name="servei" value="${escapar(servei)}">
                <span>${escapar(servei)}</span>
                <span class="detall">${formatPreu(preusServeis[servei])}</span>
            </label>
        `);
    }
    document.getElementById("serveis").innerHTML = contingutServeis.join("");
}

// Taula de reserves amb filtre per tipus (opció 5 del menú)
function renderitzarTaulaReserves() {
    const tbody = document.querySelector("#taulaReserves tbody");
    const buida = document.getElementById("buida");
    tbody.innerHTML = "";

    let visibles = 0;
    for (const [codi, reserva] of reserves) {
        if (filtreTipus !== "Totes" && reserva.tipus !== filtreTipus) {
            continue;
        }
        visibles++;

        const tr = document.createElement("tr");
        const serveis = reserva.serveis.length > 0 ? reserva.serveis.join(", ") : "—";

        tr.innerHTML = `
            <td><span class="etiqueta-codi">${codi}</span></td>
            <td><span class="etiqueta-tipus">${escapar(reserva.tipus)}</span></td>
            <td>${formatPreu(reserva.preuTotal)}</td>
            <td>${escapar(serveis)}</td>
            <td><button type="button" class="boto petit" data-alliberar="${codi}">Alliberar</button></td>
        `;
        tbody.appendChild(tr);
    }

    const descripcioFiltre = filtreTipus === "Totes" ? "" : " de tipus " + filtreTipus;
    buida.hidden = visibles > 0;
    buida.textContent = "No hi ha reserves" + descripcioFiltre + ".";
}

// Tota la interfície es refresca després de cada operació
function renderitzarTot() {
    renderitzarDisponibilitat();
    renderitzarOpcionsReserva();
    renderitzarTaulaReserves();
    actualizarPreuTotal();
}

// --- Càlcul del preu total en viu ---
function serveisSeleccionats() {
    return [...document.querySelectorAll('input[name="servei"]:checked')].map(i => i.value);
}

function tipusSeleccionat() {
    const seleccionat = document.querySelector('input[name="tipus"]:checked');
    return seleccionat ? seleccionat.value : null;
}

function actualizarPreuTotal() {
    const tipus = tipusSeleccionat();
    const element = document.getElementById("preuTotal");
    if (!tipus) {
        element.textContent = "0,00 €";
        return;
    }
    element.textContent = formatPreu(calcularPreuTotal(tipus, serveisSeleccionats()));
}

// --- Esdeveniments ---

document.getElementById("formReserva").addEventListener("submit", function (evento) {
    evento.preventDefault();
    const missatge = document.getElementById("missatgeReserva");

    const tipus = tipusSeleccionat();
    if (!tipus) {
        mostrarResultat(missatge, "error", "Selecciona un tipus d'habitació.");
        return;
    }

    const reserva = reservarHabitacio(tipus, serveisSeleccionats());
    if (reserva === null) {
        mostrarResultat(missatge, "error",
            "No queden habitacions disponibles de tipus " + escapar(tipus) + ".");
        return;
    }

    mostrarResultat(missatge, "ok",
        `Reserva creada correctament.<br>
         Codi de reserva: <span class="codi">${reserva.codi}</span><br>
         Preu total de la reserva: ${formatPreu(reserva.preuTotal)}`);

    renderitzarTot();
});

document.getElementById("formAlliberar").addEventListener("submit", function (evento) {
    evento.preventDefault();
    const missatge = document.getElementById("missatgeAlliberar");
    const codi = parseInt(document.getElementById("codiAlliberar").value, 10);

    if (alliberarHabitacio(codi)) {
        mostrarResultat(missatge, "ok", "Reserva alliberada correctament.");
    } else {
        mostrarResultat(missatge, "error", "Codi de reserva no trobat.");
    }

    document.getElementById("codiAlliberar").value = "";
    renderitzarTot();
});

document.getElementById("formConsulta").addEventListener("submit", function (evento) {
    evento.preventDefault();
    const resultat = document.getElementById("resultatConsulta");
    const codi = parseInt(document.getElementById("codiConsulta").value, 10);
    const reserva = reserves.get(codi);

    if (!reserva) {
        mostrarResultat(resultat, "error", "Codi de reserva no trobat.");
        return;
    }

    const llistatServeis = reserva.serveis.length > 0
        ? "<ul>" + reserva.serveis.map(s => "<li>" + escapar(s) + "</li>").join("") + "</ul>"
        : "<br>Sense serveis addicionals.";

    mostrarResultat(resultat, "ok",
        `<strong>Dades de la reserva:</strong><br>
         Codi de reserva: <span class="codi">${codi}</span><br>
         Tipus d'habitació: ${escapar(reserva.tipus)}<br>
         Preu total: ${formatPreu(reserva.preuTotal)}<br>
         Serveis addicionals:${llistatServeis}`);
});

// Filtres per tipus de reserva
document.getElementById("filtresTipus").addEventListener("click", function (evento) {
    const boto = evento.target.closest(".filtre");
    if (!boto) return;

    filtreTipus = boto.dataset.tipus;
    document.querySelectorAll(".filtre").forEach(b => b.classList.remove("activa"));
    boto.classList.add("activa");
    renderitzarTaulaReserves();
});

// Botó "Alliberar" de cada fila de la taula
document.querySelector("#taulaReserves").addEventListener("click", function (evento) {
    const boto = evento.target.closest("[data-alliberar]");
    if (!boto) return;

    const codi = parseInt(boto.dataset.alliberar, 10);
    alliberarHabitacio(codi);

    const missatge = document.getElementById("missatgeAlliberar");
    mostrarResultat(missatge, "ok", "Reserva " + codi + " alliberada correctament.");
    renderitzarTot();
});

// Actualització en viu del preu total
document.getElementById("formReserva").addEventListener("change", actualizarPreuTotal);

// --- Inicialització ---
renderitzarTot();
