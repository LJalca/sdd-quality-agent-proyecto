# language: es
Característica: Registro digital de peso por caja
  Como operador de recepción
  Quiero registrar el peso de cada caja en una descarga activa
  Para llevar trazabilidad digital del peso recibido

  Antecedentes:
    Dado que existe una descarga activa iniciada

  Escenario: AC-1 Registro exitoso de peso
    Cuando registro el peso 25.5 kg de la caja 1
    Entonces la respuesta es 201
    Y el registro contiene numeroCaja 1 y pesoKg 25.5
    Y el registro incluye fechaRegistro y turno

  Escenario: AC-3 Consulta de registros de una descarga
    Cuando registro el peso 18.0 kg de la caja 2
    Y consulto los registros de la descarga
    Entonces la respuesta es 200
    Y el total de registros es 1

  Escenario: AC-4 Peso inválido
    Cuando intento registrar peso 0 kg en la caja 1
    Entonces la respuesta es 400
    Y el error tiene codigo "PESO_INVALIDO"

  Escenario: Edge caja duplicada
    Cuando registro el peso 10.0 kg de la caja 3
    Y intento registrar el peso 11.0 kg de la caja 3 otra vez
    Entonces la respuesta es 409
    Y el error tiene codigo "CAJA_DUPLICADA"

  Escenario: Edge descarga no activa
    Cuando finalizo la descarga
    Y intento registrar el peso 10.0 kg de la caja 99
    Entonces la respuesta es 409
    Y el error tiene codigo "DESCARGA_NO_ACTIVA"

  Escenario: Edge peso atípico sin confirmación
    Cuando intento registrar peso 0.8 kg en la caja 4 sin confirmar
    Entonces la respuesta es 422
    Y el error tiene codigo "PESO_ATIPICO_SIN_CONFIRMACION"

  Escenario: Edge peso atípico con confirmación
    Cuando registro peso atípico 0.8 kg en la caja 5 confirmado
    Entonces la respuesta es 201
    Y el registro contiene pesoKg 0.8

  Escenario: Edge error HTTP estructurado
    Cuando intento registrar peso 0 kg en la caja 1
    Entonces la respuesta es 400
    Y el cuerpo de error es JSON con codigo y mensaje
