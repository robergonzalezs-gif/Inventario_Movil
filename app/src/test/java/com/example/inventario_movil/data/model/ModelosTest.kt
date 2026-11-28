package com.example.inventario_movil.data.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class ModelosTest : StringSpec({

    "Producto detecta bajo stock cuando cantidadDisponible es menor o igual al minimo" {
        val critico = Producto(
            sku = "SKU-1",
            nombre = "Switch",
            descripcion = "Switch 24p",
            categoriaId = "CAT-01",
            nombreCategoria = "Redes",
            marca = "TP-Link",
            cantidadDisponible = 5,
            stockMinimo = 5,
            precioClp = 100000L
        )
        critico.esBajoStock shouldBe true
        critico.textoEstadoStock shouldBe "Stock Crítico / Bajo"
        critico.valorTotalStockClp shouldBe 500000L

        val saludable = critico.copy(cantidadDisponible = 10)
        saludable.esBajoStock shouldBe false
        saludable.textoEstadoStock shouldBe "Disponible"
        saludable.valorTotalStockClp shouldBe 1000000L
    }

    "formatearClp formatea correctamente montos en pesos chilenos" {
        val formateado = formatearClp(89990L)
        formateado shouldContain "89"
        formateado shouldContain "990"
        formateado shouldContain "CLP"
    }

    "IndicadoresEconomicosClp formatea UF y UTM en CLP y calcula equivalencia en UF" {
        val indicadores = IndicadoresEconomicosClp(
            valorUfClp = 38500.4,
            valorUtmClp = 67294.0,
            ipcPorcentaje = 0.5,
            fechaActualizacion = "2026-11-28"
        )

        indicadores.ufFormateadaClp shouldContain "CLP"
        indicadores.utmFormateadaClp shouldContain "CLP"
        indicadores.calcularEquivalenteUf(77000L) shouldContain "UF"
        indicadores.calcularEquivalenteUf(0L) shouldBe "0,00 UF"

        val invalido = indicadores.copy(valorUfClp = 0.0)
        invalido.calcularEquivalenteUf(50000L) shouldBe "0,00 UF"
    }

    "DTOs de mindicador y modelos de dominio conservan sus propiedades" {
        val item = IndicadorItemDto("uf", "Unidad de fomento", "Pesos", "2026-11-28", 38500.0)
        val resp = MindicadorResponse("2026-11-28", uf = item, utm = item, ipc = item)
        resp.uf?.valor shouldBe 38500.0
        resp.utm?.unidadMedida shouldBe "Pesos"

        val cat = Categoria("CAT-01", "Redes", "Equipos de red")
        cat.nombre shouldBe "Redes"

        val usr = Usuario("USR-1", "test", "Test User", "test@cl.cl", "1234", Rol.ADMIN)
        usr.rol.nombreMostrar shouldBe "Administrador MVP"
        usr.rol.descripcion shouldContain "Gestiona"

        val mov = MovimientoInventario(
            "MOV-1", "SKU-1", "Switch", TipoMovimiento.AJUSTE, 10,
            "USR-1", "Test User", Rol.ADMIN, "28-11-2026 10:00", "Nota"
        )
        mov.tipo.nombreMostrar shouldBe "Ajuste de Inventario"
    }
})
