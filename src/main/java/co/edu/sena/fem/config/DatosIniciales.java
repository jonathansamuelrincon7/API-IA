package co.edu.sena.fem.config;

import co.edu.sena.fem.model.Afiliacion;
import co.edu.sena.fem.model.Cargo;
import co.edu.sena.fem.model.Empleado;
import co.edu.sena.fem.model.TipoPrestamo;
import co.edu.sena.fem.repository.AfiliacionRepository;
import co.edu.sena.fem.repository.CargoRepository;
import co.edu.sena.fem.repository.EmpleadoRepository;
import co.edu.sena.fem.repository.TipoPrestamoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carga datos de prueba SOLO si la base está vacía (por si no se ejecutó sql/fem.sql).
 * Mismos datos que el script SQL.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final CargoRepository cargoRepo;
    private final TipoPrestamoRepository tipoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final AfiliacionRepository afiliacionRepo;

    public DatosIniciales(CargoRepository cargoRepo, TipoPrestamoRepository tipoRepo,
                          EmpleadoRepository empleadoRepo, AfiliacionRepository afiliacionRepo) {
        this.cargoRepo = cargoRepo;
        this.tipoRepo = tipoRepo;
        this.empleadoRepo = empleadoRepo;
        this.afiliacionRepo = afiliacionRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (tipoRepo.count() == 0) {
            tipoRepo.save(new TipoPrestamo("Vehiculo", bd("80000000"), 60, bd("1.2")));
            tipoRepo.save(new TipoPrestamo("Libre", bd("20000000"), 36, bd("1.8")));
            tipoRepo.save(new TipoPrestamo("Educativo", bd("15000000"), 48, bd("0.9")));
            tipoRepo.save(new TipoPrestamo("Libranza", bd("10000000"), 24, bd("1.5")));
        }
        if (cargoRepo.count() > 0) return;

        Cargo gerente = cargoRepo.save(new Cargo("Gerente de proyecto", bd("9500000")));
        Cargo dev = cargoRepo.save(new Cargo("Desarrollador", bd("6200000")));
        Cargo analista = cargoRepo.save(new Cargo("Analista de datos", bd("5400000")));
        Cargo soporte = cargoRepo.save(new Cargo("Soporte técnico", bd("3100000")));
        Cargo aux = cargoRepo.save(new Cargo("Auxiliar administrativo", bd("2100000")));

        Empleado e1 = emp("1052380111", "Laura Marcela", "Gómez Ríos", "3101112233", "laura.gomez@fem.test", "Cra 10 # 15-20, Duitama", "1990-04-12", gerente, "9500000");
        Empleado e2 = emp("1052380222", "Carlos Andrés", "Pérez Molina", "3112223344", "carlos.perez@fem.test", "Cl 18 # 9-45, Duitama", "1995-08-30", dev, "6200000");
        Empleado e3 = emp("1052380333", "Diana Paola", "Suárez Niño", "3123334455", "diana.suarez@fem.test", "Av Américas # 30-12, Duitama", "1998-01-22", analista, "5400000");
        Empleado e4 = emp("1052380444", "Jorge Iván", "Martínez Rojas", "3134445566", "jorge.martinez@fem.test", "Cl 5 # 3-10, Paipa", "1987-11-03", soporte, "3100000");
        Empleado e5 = emp("1052380555", "Paula Andrea", "Castro León", "3145556677", "paula.castro@fem.test", "Cra 20 # 22-08, Sogamoso", "2001-06-15", aux, "2100000");
        Empleado e6 = emp("1052380666", "Miguel Ángel", "Rincón Vargas", "3156667788", "miguel.rincon@fem.test", "Cl 12 # 14-33, Duitama", "1993-09-09", dev, "6200000");

        afi(e1, "2024-02-01", "500000", "11000000");
        afi(e2, "2024-06-01", "300000", "5400000");
        afi(e3, "2025-01-15", "250000", "3500000");
        afi(e4, "2025-03-01", "150000", "1650000");
        afi(e6, "2025-09-01", "300000", "1200000");
        // e5 (Paula) queda sin afiliar para demostrar RN-02.
        log.info("FEM: datos de prueba cargados (5 cargos, 6 empleados, 5 afiliaciones, 4 tipos de préstamo).");
    }

    private Empleado emp(String doc, String nom, String ape, String cel, String correo, String dir,
                         String nac, Cargo cargo, String salario) {
        Empleado e = new Empleado();
        e.setDocumento(doc);
        e.setNombres(nom);
        e.setApellidos(ape);
        e.setCelular(cel);
        e.setCorreo(correo);
        e.setDireccion(dir);
        e.setFechaNacimiento(LocalDate.parse(nac));
        e.setCargo(cargo);
        e.setSalario(bd(salario));
        e.setActivo(true);
        return empleadoRepo.save(e);
    }

    private void afi(Empleado e, String fecha, String aporte, String saldo) {
        Afiliacion a = new Afiliacion();
        a.setEmpleado(e);
        a.setFechaAfiliacion(LocalDate.parse(fecha));
        a.setAporteMensual(bd(aporte));
        a.setSaldoAhorro(bd(saldo));
        a.setActiva(true);
        afiliacionRepo.save(a);
    }

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }
}
