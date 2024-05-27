---
title: Laboratorio de Programación Orientada a Objetos
author: acá van sus nombres
---

El enunciado del laboratorio se encuentra en [este link](https://docs.google.com/document/d/1wLhuEOjhdLwgZ4rlW0AftgKD4QIPPx37Dzs--P1gIU4/edit#heading=h.xe9t6iq9fo58).

# 1. Tareas
Pueden usar esta checklist para indicar el avance.

## Verificación de que pueden hacer las cosas.
- [x] Java 17 instalado. Deben poder compilar con `make` y correr con `make run` para obtener el mensaje de ayuda del programa.

## 1.1. Interfaz de usuario
- [x] Estructurar opciones
- [x] Construir el objeto de clase `Config`

## 1.2. FeedParser
- [x] `class Article`
    - [x] Atributos
    - [x] Constructor
    - [x] Método `print`
    - [x] _Accessors_
- [x] `parseXML`

## 1.3. Entidades nombradas
- [x] Pensar estructura y validarla con el docente
- [x] Implementarla
- [x] Extracción
    - [x] Implementación de heurísticas
- [x] Clasificación
    - [x] Por tópicos
    - [x] Por categorías
- Estadísticas
    - [x] Por tópicos
    - [x] Por categorías
    - [x] Impresión de estadísticas
- Puntos Esterlla
    - [x] Provincias
    - [ ] OpenAI

## 1.4 Limpieza de código
- [x] Pasar un formateador de código
- [x] Revisar TODOs

# 2. Experiencia

A la hora de hacer las heuristicas, tener la libertad de como hacerlas nos parecio muy interesante. Poder investagar y probar distintas ideas que requerian es uso de herramientas externas (por lo general APIs) nos permitio utilizar cosas que ya conciamos de formas distintas a las que habiamos aprendido. Aunque algunas ideas no hayan funcionado, probarlas nos dio a enteder que podriamos mejorar en caso de tener que encarar otro proyecto como este.

# 3. Preguntas
1. Explicar brevemente la estructura de datos elegida para las entidades nombradas.

Primero implementamos la superclase NamedEntity, que contiene:
~~~
    protected String id;            //nombre
    protected int amount;           //cuantas veces aparece
    private List<String> Topic;     //lista de topicos
~~~
A partir de esta hicimos una subclase por cada categoria, donde podiamos agregar variables segun la informacion extra que quisieramos.
Para poder distiguir dos entidades nombradas que pudieran llegar a tener el mismo id pero que son de dos categorias distintasusamos los metodos `.getClass().getSimpleName()`.

2. Explicar brevemente cómo se implementaron las heurísticas de extracción.

    - AcronymHeuristic: dada una lista de candidatos (palabras de los articulos y que coinciden con entidades del diccionario), filtra aquellos que sean acrónimos, por ej.: USA, CABA, CGT, a traves de la utilizacion de una expresion regular (?:[A-Z]\\.?){2,} que busca secuencias de dos o mas mayusculas, pudiendo estar separadas por puntos.
  
    - ProvincesHeuristic: dada una lista de candidatos, filtra aquellas provincias que aparezcan dentro de la API del Servicio de Normalización de Datos Geográficos de Argentina (https://datosgobar.github.io/georef-ar-api/), conectandose a la API, consumiendola y luego comparando el candidato, con cada provincia dentro del array JSON que contiene las provincias.

    - ModifiedCapitalizedHeuristic: dada una lista de candidatos, filtra los grupos de palabras que empiezan con mayuscula. Es identico a CapitalizedWordHeuristic, pero sin la linea `text = text.replaceAll("[-+.^:,\"]", "");`. Esta junta palabras que estan separadas por punto, comas, etc., y en caso de ser ambas mayusculas las toma como una entidad nomabrada. Un ejemplo de esto se puede ver en estos resultados sacados el 25 de mayo:

    |ModifiedCapitalizedHeuristic|CapitalizedWordHeuristic|
    |:---------------------:|:---------------------:|
    |Mayo (16)|Mayo (9)|
    ||Mayo Milei (2)|
    ||Mayo El (1)|
    ||Mayo Esperamos (1)|
    ||Mayo Les (1)|
    ||Mayo Passerini (1)|
    ||Mayo Numerosos (1)|

# 4. Extras
#### Completar los campos específicos de cada entidad nombrada de manera realista o semi-realista
Lo que hicimos fue que una vez que teniamos la lista de entidades completa, habiendo usado la Heuristica y comparado con el diccionario dado por la catedra, creamos un objeto de la clase LatYLon. Esta clase la creamos nosotros y contiene 2 metodos, uno que se llama extractCandidates y otro FetchApiData. La idea es que en extractCandidates con la lista de entidades (Notemos que puede y suele tener mas objetos que no son del tipo LOCATION), saquemos los objetos de tipo LOCATION de esa lista y los metamos en una nueva lista que será la que pasaremos como parametro a fetchApiData. En sintesis, fetchApiData se conectará con la API del gobierno que contiene todas las provincias de Argentina con informacion sobre estas mismas, y haremos que en este mismo metodo, compare las provincias que obtuvo a partir de la API, con las entidades de tipo LOCATION que obtuvimos en la lista de entidades y cree una nueva lista de tipo LOCATION con objetos de este tipo que tengan la latitud y longitud actualizada.
Problemas:
Tuvimos problemas con la euristica "AcronymHeuristic". Ya que en esta heuristica, teniamos los acronimos de las provincias, como CABA. Entonces al querer comparar CABA con Buenos Aires, no podiamos actualizar su latitud y longitud.

Tambien nos sucedio que el diccionario entregado por la Catedra no incluia provincias como "La Rioja". Entonces La Rioja no pertenecia a la clase LOCATION sino a la clase OTHER y eso nos impedia que le añadamos la latitud y longitud.

#### Utilizar una API de procesamiento de lenguaje natural para categorizar y etiquetar entidades nombradas

Este punto estrella no pudimos completarlo (lo dejamos incompleto en la branch openai). La idea era pasarle al modelo `davinci-002` el texto precedido de una prompt en la que le decimos que nos de las entidades nombradas y como queriamos que formatee su respuesta. Esto tambien nos permitiria pedirle informacion extra sobre cada entidad nombrada segun su categoria.
A la hora de mandar la request a la API a traves de nuestro programa tuvimos muchos problemas a la hora de formatear el json que enviamos(error 400). Para probar, usamos curl y pudimos evitar los problemas de formato, pero nos daba un error de presupuesto (429) a pesar de que teniamos el presupuesto que viene con una cuenta gratis. Buscamos como correjir este ultimo error pero no pudimos. Una buena alternativa hubiera sido probar otra API de procesamiento de lenguaje natura.