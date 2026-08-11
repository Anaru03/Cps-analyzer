let edad: integer = 20;
let nombre: string = "Compiscript";
let activo: boolean = true;

const LIMITE: integer = 10;

let suma: integer = edad + LIMITE;
let producto: integer = edad * 2;

@

if (edad >= 18) {
    print("Mayor de edad");
} else {
    print("Menor de edad");
}

let contador: integer = 0;

while (contador < 3) {
    print(contador);
    contador = contador + 1;
}

#

switch (edad) {
    case 18:
        print("Tiene 18");
    case 20:
        print("Tiene 20");
    default:
        print("Otra edad");
}

&