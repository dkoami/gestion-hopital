import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutCommande } from './ajout-commande';

describe('AjoutCommande', () => {
  let component: AjoutCommande;
  let fixture: ComponentFixture<AjoutCommande>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutCommande],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutCommande);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
