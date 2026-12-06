from copy import deepcopy

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.opc.constants import RELATIONSHIP_TYPE as RT


source = r"C:\Users\danie\CompuLocal\Estudios\Fidelitas\4to Cuatri\Programacion Cliente Servidor\Proyecto\ProyectoFinalAvance2_DanielRodriguez_Editable.docx"
output = r"C:\Users\danie\CompuLocal\Estudios\Fidelitas\4to Cuatri\Programacion Cliente Servidor\Proyecto\ProyectoFinalAvance2_DanielRodriguez_Punto4_Editable.docx"
doc = Document(source)

# Change only the professor's name while keeping the original run formatting.
profesor = doc.paragraphs[2]
assert profesor.text == "Profesor: Juan diego Pacheco Jimenez "
profesor.runs[0].text = "Profesor del curso: JIMENEZ RETANA EDWARD JOAQUIN"
profesor.runs[1].text = ""

# Retain the original bold title formatting.
avance = doc.paragraphs[4]
assert avance.text == "Segundo Avance "
avance.runs[0].text = "Avance 2"


def add_hyperlink(paragraph, text, url, formatting_run):
    paragraph.clear()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    relationship_id = paragraph.part.relate_to(url, RT.HYPERLINK, is_external=True)

    hyperlink = OxmlElement("w:hyperlink")
    hyperlink.set(qn("r:id"), relationship_id)
    run = OxmlElement("w:r")
    properties = deepcopy(formatting_run._r.rPr) if formatting_run._r.rPr is not None else OxmlElement("w:rPr")

    color = OxmlElement("w:color")
    color.set(qn("w:val"), "0563C1")
    properties.append(color)
    underline = OxmlElement("w:u")
    underline.set(qn("w:val"), "single")
    properties.append(underline)
    run.append(properties)

    text_element = OxmlElement("w:t")
    text_element.text = text
    run.append(text_element)
    hyperlink.append(run)
    paragraph._p.append(hyperlink)


formatting_run = doc.paragraphs[5].runs[0]
add_hyperlink(doc.paragraphs[6], "Video defensa", "https://youtu.be/-qkaKKi6zu4", formatting_run)
add_hyperlink(
    doc.paragraphs[7],
    "Repositorio GitHub",
    "https://github.com/Danrod12/Proyecto-Cliente-Servidor---Daniel-Rodriguez.git",
    formatting_run,
)

doc.save(output)
print(output)
