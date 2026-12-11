package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ProductoRepository;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findDisponibles() {
        return productoRepository.findDisponibles();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Producto> findPage(Pageable pageable) {
        return productoRepository.findAllOrdenado(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Producto> findPageByProveedor(Long proveedorId, Pageable pageable) {
        return productoRepository.findByProveedorId(proveedorId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto findById(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(Producto producto) {
        productoRepository.save(producto);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productoRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void descontarStock(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a cero.");
        }
        int updated = productoRepository.descontarStockAtomico(productoId, cantidad);
        if (updated == 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente o producto no disponible (ID: " + productoId + ").");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return productoRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBajoStock(int umbral) {
        return productoRepository.countBajoStock(umbral);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByProveedor(Long proveedorId) {
        return productoRepository.countByProveedorId(proveedorId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countBajoStockPorProveedor(Long proveedorId, int umbral) {
        return productoRepository.countBajoStockPorProveedor(proveedorId, umbral);
    }
}
