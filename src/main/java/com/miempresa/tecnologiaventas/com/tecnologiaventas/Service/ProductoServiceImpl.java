package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Dao.ProductoDaoImp;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;

@Service
public class ProductoServiceImpl implements ProductoService {
    @Autowired
    private ProductoDaoImp productoDao;

    @Override
    public List<Producto> findAll() {
        return productoDao.findAll();
    }

    @Override
    public Producto findById(Long id) {
        return productoDao.findOne(id);
    }

    @Override
    public void save(Producto producto) {
        productoDao.save(producto);
    }

    @Override
    public void delete(Long id) {
        productoDao.delete(id);
    }

    @Override
    @Transactional
    public void descontarStock(Long productoId, int cantidad) {
        Producto producto = productoDao.findOne(productoId);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        if (producto.getExistencias() < cantidad) {
            throw new IllegalArgumentException("No hay suficientes existencias");
        }
        producto.setExistencias(producto.getExistencias() - cantidad);
        productoDao.save(producto);
    }
}
