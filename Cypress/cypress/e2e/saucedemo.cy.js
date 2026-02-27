describe('SauceDemo - Agregar 4 productos al carrito', () => {
  
  const productos = [
    'Sauce Labs Backpack',
    'Sauce Labs Bike Light',
    'Sauce Labs Bolt T-Shirt',
    'Sauce Labs Fleece Jacket'
  ]

  beforeEach(() => {
    cy.visit('https://www.saucedemo.com/')
  })

  it('Login exitoso y agregar 4 productos al carrito', () => {
    // Login
    cy.get('#user-name').type('standard_user')
    cy.get('#password').type('secret_sauce')
    cy.get('#login-button').click()

    // Verificar que llegamos al inventario
    cy.get('#inventory_container').should('be.visible')
    cy.title().should('include', 'Swag Labs')
    cy.log('✅ Login exitoso')

    // Agregar los 4 productos
    productos.forEach((nombreProducto) => {
      cy.contains('.inventory_item_name', nombreProducto)
        .closest('.inventory_item')
        .within(() => {
          cy.get('.inventory_item_price').then(($precio) => {
            cy.log(`🛒 Agregando: ${nombreProducto} - ${$precio.text()}`)
            console.log(`Agregando al carrito: ${nombreProducto} | Precio: ${$precio.text()}`)
          })
          cy.get('button').click()
        })
    })

    // Verificar que el carrito tiene 4 productos
    cy.get('.shopping_cart_badge')
      .should('be.visible')
      .and('have.text', '4')

    cy.log('✅ 4 productos agregados correctamente al carrito')
    console.log('✅ Test completado: 4 productos en el carrito')

    // Ir al carrito y verificar los productos
    cy.get('.shopping_cart_link').click()
    cy.get('.cart_item').should('have.length', 4)

    // Imprimir los productos en el carrito
    cy.get('.cart_item').each(($item) => {
      cy.wrap($item).find('.inventory_item_name').then(($nombre) => {
        cy.wrap($item).find('.inventory_item_price').then(($precio) => {
          console.log(`  📦 ${$nombre.text()} - ${$precio.text()}`)
          cy.log(`📦 ${$nombre.text()} - ${$precio.text()}`)
        })
      })
    })

    cy.log('✅ Verificación del carrito completada')
  })

})