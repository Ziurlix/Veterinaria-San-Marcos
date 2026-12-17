const CATALOGO_SERVICIOS = {
  'Consulta General': [
    { valor: 'Consulta general ($15.000)', texto: 'Consulta general - $15.000', especies: ['Perro', 'Gato'] },
    { valor: 'Consulta urgencia ($25.000)', texto: 'Consulta urgencia - $25.000', especies: ['Perro', 'Gato'] },
    { valor: 'Control postoperatorio ($10.000)', texto: 'Control postoperatorio - $10.000', especies: ['Perro', 'Gato'] },
    { valor: 'Consulta ave / conejo ($18.000)', texto: 'Consulta ave / conejo - $18.000', especies: ['Ave', 'Conejo'] },
    { valor: 'Segunda opinión médica ($20.000)', texto: 'Segunda opinión médica - $20.000', especies: ['Perro', 'Gato', 'Ave', 'Conejo'] }
  ],
  Vacunación: [
    { valor: 'Vacuna antirrábica canina ($12.000)', texto: 'Vacuna antirrábica canina - $12.000', especies: ['Perro'] },
    { valor: 'Vacuna séxtuple canina ($18.000)', texto: 'Vacuna séxtuple canina - $18.000', especies: ['Perro'] },
    { valor: 'Vacuna Bordetella canina ($14.000)', texto: 'Vacuna Bordetella canina - $14.000', especies: ['Perro'] },
    { valor: 'Vacuna bivalente felina ($15.000)', texto: 'Vacuna bivalente felina - $15.000', especies: ['Gato'] },
    { valor: 'Vacuna triple felina ($17.000)', texto: 'Vacuna triple felina - $17.000', especies: ['Gato'] },
    { valor: 'Vacuna antirrábica felina ($12.000)', texto: 'Vacuna antirrábica felina - $12.000', especies: ['Gato'] }
  ],
  Cirugía: [
    { valor: 'Esterilización hembra canina ($80.000)', texto: 'Esterilización hembra canina - $80.000', especies: ['Perro'] },
    { valor: 'Esterilización macho canino ($60.000)', texto: 'Esterilización macho canino - $60.000', especies: ['Perro'] },
    { valor: 'Esterilización hembra felina ($65.000)', texto: 'Esterilización hembra felina - $65.000', especies: ['Gato'] },
    { valor: 'Esterilización macho felino ($50.000)', texto: 'Esterilización macho felino - $50.000', especies: ['Gato'] },
    { valor: 'Extirpación de tumor cutáneo ($120.000)', texto: 'Extirpación de tumor cutáneo - $120.000', especies: ['Perro', 'Gato'] },
    { valor: 'Cesárea de urgencia ($180.000)', texto: 'Cesárea de urgencia - $180.000', especies: ['Perro', 'Gato'] }
  ],
  Desparasitación: [
    { valor: 'Desparasitación interna pequeños (<10 kg) ($8.000)', texto: 'Desparasitación interna pequeños (<10 kg) - $8.000', especies: ['Perro'] },
    { valor: 'Desparasitación interna medianos (10-25 kg) ($9.500)', texto: 'Desparasitación interna medianos (10-25 kg) - $9.500', especies: ['Perro'] },
    { valor: 'Desparasitación interna grandes (>25 kg) ($11.000)', texto: 'Desparasitación interna grandes (>25 kg) - $11.000', especies: ['Perro'] },
    { valor: 'Desparasitación interna felina ($8.000)', texto: 'Desparasitación interna felina - $8.000', especies: ['Gato'] },
    { valor: 'Antiparasitario externo (pipeta) ($7.500)', texto: 'Antiparasitario externo (pipeta) - $7.500', especies: ['Perro', 'Gato'] }
  ],
  'Exámenes clínicos': [
    { valor: 'Hemograma completo ($22.000)', texto: 'Hemograma completo - $22.000', especies: ['Perro', 'Gato'] },
    { valor: 'Perfil bioquímico completo ($35.000)', texto: 'Perfil bioquímico completo - $35.000', especies: ['Perro', 'Gato'] },
    { valor: 'Radiografía (1 proyección) ($28.000)', texto: 'Radiografía (1 proyección) - $28.000', especies: ['Perro', 'Gato'] },
    { valor: 'Ecografía abdominal ($45.000)', texto: 'Ecografía abdominal - $45.000', especies: ['Perro', 'Gato'] },
    { valor: 'Test de leishmaniasis ($18.000)', texto: 'Test de leishmaniasis - $18.000', especies: ['Perro'] }
  ],
  'Procedimientos y Cuidados': [
    { valor: 'Corte de uñas ($5.000)', texto: 'Corte de uñas - $5.000', especies: ['Perro', 'Gato'] },
    { valor: 'Limpieza dental ($55.000)', texto: 'Limpieza dental - $55.000', especies: ['Perro', 'Gato'] },
    { valor: 'Microchip identificación ($15.000)', texto: 'Microchip identificación - $15.000', especies: ['Perro', 'Gato'] },
    { valor: 'Hospitalización (por día) ($30.000)', texto: 'Hospitalización (por día) - $30.000', especies: ['Perro', 'Gato'] }
  ]
};

export default CATALOGO_SERVICIOS;
