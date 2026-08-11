let edad: integer = 20;
let nombre: string = "Compiscript";
let activo: boolean = true;

const LIMITE: integer = 10;

let suma: integer = edad + LIMITE;
let producto: integer = edad * 2;

let numeros: integer[] = [10, 20, 30];
print(numeros[0]);

@

function sumar(a: integer, b: integer): integer {
    return a + b;
}

function multiplicar(a: integer, b: integer): integer {
    return a * b;
}

let resultadoSuma: integer = sumar(5, 3);
let resultadoMultiplicacion: integer = multiplicar(4, 2);

class Persona {
    let nombre: string;

    function constructor(nombre: string) {
        this.nombre = nombre;
    }

    function saludar(): string {
        return this.nombre;
    }
}

#

class Mascota {
    let nombre: string;

    function constructor(nombre: string) {
        this.nombre = nombre;
    }

    function obtenerNombre(): string {
        return this.nombre;
    }
}

let persona: Persona = new Persona("Ana");
let mascota: Mascota = new Mascota("Toby");

if (edad >= 18) {
    print("Mayor de edad");
} else {
    print("Menor de edad");
}

let contador: integer = 0;

while (contador < 3) {
    contador = contador + 1;
}

foreach (numero in numeros) {
    print(numero);
}

&